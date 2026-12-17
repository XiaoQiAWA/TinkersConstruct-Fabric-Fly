package slimeknights.tconstruct.client.model;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.UnbakedCuboidGeometry;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import cn.neoforged.neoforge.client.model.ExtraFaceData;
import cn.neoforged.neoforge.client.model.FaceDataStore;
import cn.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import cn.neoforged.neoforge.fluids.FluidStack;
import slimeknights.mantle.fluid.FluidType;
import cn.neoforged.neoforge.model.data.ModelData;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jspecify.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.mantle.client.model.NativeBlockColorData;
import slimeknights.mantle.client.model.util.ModelHelper;
import slimeknights.mantle.fluid.texture.FluidTextureManager;
import slimeknights.mantle.util.RetexturedHelper;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfoLoader;
import slimeknights.tconstruct.library.client.model.ModelProperties;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Native 26.1 block-state model replacements for Tinkers' dynamic block
 * loaders. The legacy loaders are still used as a resource compatibility
 * boundary, but all state-dependent geometry is baked through the 26.1
 * {@link BlockStateModel} API.
 */
public final class NativeTinkerBlockStateModel {
  /**
   * Returns true when the current client model set resolved the state to the
   * native tank model. Legacy block entity renderers use this as a fallback
   * guard, avoiding a second fluid pass while still working with resource
   * packs or older blockstate definitions that do not resolve natively.
   */
  public static boolean isNativeTankModel(BlockState state) {
    // 26.4 的液体统一交给方块实体渲染器绘制（FluidCuboid 数据），原生模型只负责外壳，
    // 因此这里始终返回 false，避免方块实体渲染器跳过液体绘制。
    return false;
  }

  private NativeTinkerBlockStateModel() {}

  private static final Codec<FluidFace> FLUID_FACE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
    Codec.BOOL.optionalFieldOf("flowing", false).forGetter(FluidFace::flowing),
    Codec.INT.optionalFieldOf("rotation", 0).forGetter(FluidFace::rotation)
  ).apply(instance, FluidFace::new));

  private record FluidFace(boolean flowing, int rotation) {
    private FluidFace {
      if (rotation != 0 && rotation != 90 && rotation != 180 && rotation != 270) {
        throw new IllegalArgumentException("Fluid face rotation must be 0/90/180/270");
      }
    }
  }

  /** Native replacement for {@code loader: tconstruct:tank}. */
  public record TankUnbaked(
    Identifier model,
    Vector3fc fluidFrom,
    Vector3fc fluidTo,
    int increments,
    Map<String,FluidFace> fluidFaces,
    boolean forceModelFluid,
    Variant.SimpleModelState modelState
  ) implements CustomUnbakedBlockStateModel {
    public static final MapCodec<TankUnbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
      Identifier.CODEC.fieldOf("model").forGetter(TankUnbaked::model),
      ExtraCodecs.VECTOR3F.fieldOf("fluid_from").forGetter(TankUnbaked::fluidFrom),
      ExtraCodecs.VECTOR3F.fieldOf("fluid_to").forGetter(TankUnbaked::fluidTo),
      Codec.intRange(1, Integer.MAX_VALUE).fieldOf("increments").forGetter(TankUnbaked::increments),
      Codec.unboundedMap(Codec.STRING, FLUID_FACE_CODEC).optionalFieldOf("fluid_faces", Map.of()).forGetter(TankUnbaked::fluidFaces),
      Codec.BOOL.optionalFieldOf("force_model_fluid", false).forGetter(TankUnbaked::forceModelFluid),
      Variant.SimpleModelState.MAP_CODEC.forGetter(TankUnbaked::modelState)
    ).apply(instance, TankUnbaked::new));

    public TankUnbaked {
      fluidFaces = Map.copyOf(fluidFaces);
    }

    @Override
    public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
      return MAP_CODEC;
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
      resolver.markDependency(model);
    }

    @Override
    public BlockStateModel bake(ModelBaker modelBaker) {
      return new TankBaked(this, modelBaker);
    }
  }

  /** Native replacement for {@code loader: tconstruct:fluid_texture}. */
  public record FluidTextureUnbaked(
    Identifier model,
    List<String> fluidSlots,
    List<String> retexturedSlots,
    List<NativeBlockColorData> colors,
    Variant.SimpleModelState modelState
  ) implements CustomUnbakedBlockStateModel {
    public static final MapCodec<FluidTextureUnbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
      Identifier.CODEC.fieldOf("model").forGetter(FluidTextureUnbaked::model),
      Codec.STRING.listOf().optionalFieldOf("fluid_slots", List.of()).forGetter(FluidTextureUnbaked::fluidSlots),
      Codec.STRING.listOf().optionalFieldOf("retextured_slots", List.of()).forGetter(FluidTextureUnbaked::retexturedSlots),
      NativeBlockColorData.CODEC.listOf().optionalFieldOf("colors", List.of()).forGetter(FluidTextureUnbaked::colors),
      Variant.SimpleModelState.MAP_CODEC.forGetter(FluidTextureUnbaked::modelState)
    ).apply(instance, FluidTextureUnbaked::new));

    public FluidTextureUnbaked {
      fluidSlots = List.copyOf(fluidSlots);
      retexturedSlots = List.copyOf(retexturedSlots);
      colors = List.copyOf(colors);
    }

    @Override
    public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
      return MAP_CODEC;
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
      resolver.markDependency(model);
    }

    @Override
    public BlockStateModel bake(ModelBaker modelBaker) {
      return new FluidTextureBaked(this, modelBaker);
    }
  }

  /** Native replacement for {@code loader: tconstruct:material_block}. */
  public record MaterialBlockUnbaked(
    Identifier model,
    List<String> slots,
    Variant.SimpleModelState modelState
  ) implements CustomUnbakedBlockStateModel {
    public static final MapCodec<MaterialBlockUnbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
      Identifier.CODEC.fieldOf("model").forGetter(MaterialBlockUnbaked::model),
      Codec.STRING.listOf().optionalFieldOf("slots", List.of()).forGetter(MaterialBlockUnbaked::slots),
      Variant.SimpleModelState.MAP_CODEC.forGetter(MaterialBlockUnbaked::modelState)
    ).apply(instance, MaterialBlockUnbaked::new));

    public MaterialBlockUnbaked {
      slots = List.copyOf(slots);
    }

    @Override
    public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
      return MAP_CODEC;
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
      resolver.markDependency(model);
    }

    @Override
    public BlockStateModel bake(ModelBaker modelBaker) {
      return new MaterialBlockBaked(this, modelBaker);
    }
  }

  /** Common native block model operations. */
  private abstract static class BaseBaked implements BlockStateModel {
    protected final ModelBaker baker;
    protected final ResolvedModel resolved;
    protected final ModelState modelState;
    protected final BlockStateModelPart fallback;
    @Nullable
    protected final UnbakedCuboidGeometry geometry;
    protected final TextureSlots baseTextures;
    protected final TextureSlots.Data baseTextureData;

    protected BaseBaked(Identifier model, Variant.SimpleModelState state, ModelBaker baker) {
      this.baker = baker;
      this.resolved = baker.getModel(model);
      this.modelState = state.asModelState();
      this.fallback = SimpleModelWrapper.bake(baker, model, modelState);
      this.geometry = resolved.getTopGeometry() instanceof UnbakedCuboidGeometry cuboids ? cuboids : null;
      this.baseTextures = resolved.getTopTextureSlots();
      this.baseTextureData = copyBaseTextureData();
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
      output.add(fallback);
    }

    @Override
    public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial() {
      return fallback.particleMaterial();
    }

    @Override
    public int materialFlags() {
      return fallback.materialFlags();
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
      output.add(fallback);
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
      return fallback;
    }

    @Override
    public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      return fallback.particleMaterial();
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      return fallback.materialFlags();
    }

    /** Bakes a new cuboid part with the given texture overrides. */
    protected BlockStateModelPart bake(List<CuboidModelElement> elements, Map<String,Material> overrides) {
      TextureSlots.Data.Builder builder = new TextureSlots.Data.Builder();
      overrides.forEach(builder::addTexture);
      TextureSlots textures = new TextureSlots.Resolver()
        // Resolver processes entries in reverse order.  Put the base first so
        // a dynamic slot is allowed to replace the model's original texture.
        .addLast(builder.build())
        .addLast(baseTextureData)
        .resolve(resolved);
      var quads = new UnbakedCuboidGeometry(elements).bake(
        textures, baker, modelState, resolved
      );
      return new SimpleModelWrapper(quads, resolved.getTopAmbientOcclusion(), resolved.resolveParticleMaterial(textures, baker));
    }

    private TextureSlots.Data copyBaseTextureData() {
      TextureSlots.Data.Builder builder = new TextureSlots.Data.Builder();
      if (geometry != null) {
        for (CuboidModelElement element : geometry.elements()) {
          for (CuboidFace face : element.faces().values()) {
            Material material = baseTextures.getMaterial(slot(face.texture()));
            if (material != null) {
              builder.addTexture(slot(face.texture()), material);
            }
          }
        }
      }
      Material particle = baseTextures.getMaterial("particle");
      if (particle != null) {
        builder.addTexture("particle", particle);
      }
      return builder.build();
    }

    /** Returns model data without touching the block entity itself. */
    protected static ModelData modelData(BlockAndTintGetter level, BlockPos pos) {
      return level.getModelData(pos);
    }

    protected static String slot(String texture) {
      return texture.startsWith("#") ? texture.substring(1) : texture;
    }

    protected static CuboidFace copyFace(CuboidFace face, @Nullable ExtraFaceData data) {
      CuboidFace copy = new CuboidFace(
        face.cullForDirection(), face.tintIndex(), face.texture(), face.uvs(), face.rotation()
      );
      return FaceDataStore.withFaceData(copy, data == null ? FaceDataStore.faceData(face) : data);
    }

    protected static List<CuboidModelElement> copyElements(List<CuboidModelElement> source, Function<CuboidFace,CuboidFace> faceMapper) {
      List<CuboidModelElement> result = new ArrayList<>(source.size());
      for (CuboidModelElement element : source) {
        Map<Direction,CuboidFace> faces = new EnumMap<>(Direction.class);
        element.faces().forEach((direction, face) -> faces.put(direction, faceMapper.apply(face)));
        CuboidModelElement copy = new CuboidModelElement(
          element.from(), element.to(), faces, element.rotation(), element.shadeDirectionOverride(), element.lightEmission()
        );
        result.add(FaceDataStore.withElementData(copy, FaceDataStore.elementData(element)));
      }
      return result;
    }
  }

  private static final class TankBaked extends BaseBaked {
    private TankBaked(TankUnbaked definition, ModelBaker baker) {
      super(definition.model(), definition.modelState(), baker);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
      // 液体由方块实体渲染器按 FluidCuboid 数据绘制，模型这里只输出外壳
      output.add(fallback);
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
      return fallback;
    }

    @Override
    public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      return fallback.particleMaterial();
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      return fallback.materialFlags();
    }
  }

  private static final class FluidTextureBaked extends BaseBaked {
    private final FluidTextureUnbaked definition;
    private final Set<String> fluidSlots;
    private final Set<String> retexturedSlots;
    private final Map<FluidTextureKey,BlockStateModelPart> cache = new ConcurrentHashMap<>();

    private FluidTextureBaked(FluidTextureUnbaked definition, ModelBaker baker) {
      super(definition.model(), definition.modelState(), baker);
      this.definition = definition;
      this.fluidSlots = Set.copyOf(definition.fluidSlots());
      this.retexturedSlots = Set.copyOf(definition.retexturedSlots());
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
      FluidTextureKey key = key(modelData(level, pos));
      if (key == null) {
        output.add(fallback);
      } else {
        output.add(cache.computeIfAbsent(key, this::bakeDynamic));
      }
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
      FluidTextureKey key = key(modelData(level, pos));
      return key == null ? fallback : key;
    }

    @Override
    public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      FluidTextureKey key = key(modelData(level, pos));
      return key == null ? fallback.particleMaterial() : cache.computeIfAbsent(key, this::bakeDynamic).particleMaterial();
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      FluidTextureKey key = key(modelData(level, pos));
      return key == null ? fallback.materialFlags() : cache.computeIfAbsent(key, this::bakeDynamic).materialFlags();
    }

    @Nullable
    private FluidTextureKey key(ModelData data) {
      FluidStack fluid = data.get(ModelProperties.FLUID_STACK);
      if (fluid == null || fluid.isEmpty()) {
        fluid = FluidStack.EMPTY;
      } else {
        fluid = fluid.copy();
      }
      Block texture = retexturedSlots.isEmpty() ? null : data.get(RetexturedHelper.BLOCK_PROPERTY);
      if (texture == null || texture == Blocks.AIR) {
        texture = null;
      }
      if (fluid.isEmpty() && texture == null) {
        return null;
      }
      return new FluidTextureKey(fluid, texture);
    }

    private BlockStateModelPart bakeDynamic(FluidTextureKey key) {
      if (geometry == null) {
        return fallback;
      }
      FluidStack fluid = key.fluid();
      Block texture = key.texture();
      boolean hasFluid = !fluid.isEmpty() && !fluidSlots.isEmpty();
      ExtraFaceData fluidData = hasFluid ? fluidFaceData(fluid) : null;
      Map<String,Material> replacements = new HashMap<>();
      if (texture != null) {
        Material textureMaterial = new Material(ModelHelper.getParticleTexture(texture));
        for (String slot : retexturedSlots) {
          if (baseTextures.getMaterial(slot) != null) {
            replacements.put(slot, textureMaterial);
          }
        }
      }
      if (hasFluid) {
        Material fluidMaterial = fluidMaterial(fluid);
        for (String slot : fluidSlots) {
          if (baseTextures.getMaterial(slot) != null) {
            replacements.put(slot, fluidMaterial);
          }
        }
      }
      if (replacements.isEmpty()) {
        return fallback;
      }
      List<CuboidModelElement> elements = new ArrayList<>(geometry.elements().size());
      for (int index = 0; index < geometry.elements().size(); index++) {
        CuboidModelElement element = geometry.elements().get(index);
        NativeBlockColorData colorData = NativeBlockColorData.at(definition.colors(), index);
        Map<Direction,CuboidFace> faces = new EnumMap<>(Direction.class);
        boolean fluidElement = false;
        for (Map.Entry<Direction,CuboidFace> entry : element.faces().entrySet()) {
          CuboidFace face = entry.getValue();
          boolean fluidFace = hasFluid && fluidSlots.contains(slot(face.texture()));
          fluidElement |= fluidFace;
          ExtraFaceData data = fluidFace ? fluidData : colorData.applyTo(FaceDataStore.faceData(face));
          faces.put(entry.getKey(), copyFace(face, data));
        }
        ExtraFaceData elementData = fluidElement ? fluidData : colorData.applyTo(FaceDataStore.elementData(element));
        CuboidModelElement copy = new CuboidModelElement(
          element.from(), element.to(), faces, element.rotation(), element.shadeDirectionOverride(), element.lightEmission()
        );
        elements.add(FaceDataStore.withElementData(copy, elementData));
      }
      return bake(elements, replacements);
    }

    private static ExtraFaceData fluidFaceData(FluidStack fluid) {
      FluidModel fluidModel = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
        .get(fluid.getFluid().defaultFluidState());
      int color = fluidModel.fluidTintSource() == null
                  ? FluidTextureManager.getColor(fluid.getFluid())
                  : fluidModel.fluidTintSource().colorAsStack(fluid);
      int luminosity = fluid.getFluid().getLightEmission();
      return new ExtraFaceData(color == -1 ? 0xFFFFFFFF : color, luminosity, true);
    }

    private static Material fluidMaterial(FluidStack fluid) {
      FluidModel fluidModel = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
        .get(fluid.getFluid().defaultFluidState());
      return new Material(fluidModel.stillMaterial().sprite().contents().name(), fluidModel.stillMaterial().forceTranslucent());
    }
  }

  /** Stable dynamic-texture key; FluidStack does not provide value equality in 26.1. */
  private static final class FluidTextureKey {
    private final FluidStack fluid;
    @Nullable
    private final Block texture;

    private FluidTextureKey(FluidStack fluid, @Nullable Block texture) {
      this.fluid = fluid;
      this.texture = texture;
    }

    private FluidStack fluid() {
      return fluid;
    }

    @Nullable
    private Block texture() {
      return texture;
    }

    @Override
    public boolean equals(Object object) {
      return this == object || object instanceof FluidTextureKey other
          && texture == other.texture
          && FluidStack.isSameFluidSameComponents(fluid, other.fluid);
    }

    @Override
    public int hashCode() {
      return 31 * FluidStack.hashFluidAndComponents(fluid) + System.identityHashCode(texture);
    }
  }

  private static final class MaterialBlockBaked extends BaseBaked {
    private final MaterialBlockUnbaked definition;
    private final Set<String> slots;
    private final Map<MaterialVariantId,BlockStateModelPart> cache = new ConcurrentHashMap<>();
    private final Map<MaterialVariantId,Integer> particleColors = new ConcurrentHashMap<>();
    private final Map<MaterialVariantId,TextureAtlasSprite> particleSprites = new ConcurrentHashMap<>();
    private final Map<Block,List<BlockStateModelPart>> blockCache = new ConcurrentHashMap<>();
    private final Map<Block,TextureAtlasSprite> blockParticleSprites = new ConcurrentHashMap<>();

    private MaterialBlockBaked(MaterialBlockUnbaked definition, ModelBaker baker) {
      super(definition.model(), definition.modelState(), baker);
      this.definition = definition;
      this.slots = Set.copyOf(definition.slots());
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> output) {
      ModelData data = modelData(level, pos);
      Block texture = data.get(RetexturedHelper.BLOCK_PROPERTY);
      if (texture != null && texture != Blocks.AIR && !slots.isEmpty()) {
        output.addAll(blockCache.computeIfAbsent(texture, this::bakeTexture));
        cacheBlockParticle(level, pos, texture);
        return;
      }
      MaterialVariantId material = data.get(ModelProperties.MATERIAL);
      if (material == null || IMaterial.UNKNOWN_ID.equals(material) || slots.isEmpty()) {
        output.add(fallback);
      } else {
        BlockStateModelPart part = cache.computeIfAbsent(material, this::bakeMaterial);
        output.add(part);
        cacheMaterialParticle(level, pos, material);
      }
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
      ModelData data = modelData(level, pos);
      Block texture = data.get(RetexturedHelper.BLOCK_PROPERTY);
      if (texture != null && texture != Blocks.AIR && !slots.isEmpty()) {
        blockCache.computeIfAbsent(texture, this::bakeTexture);
        cacheBlockParticle(level, pos, texture);
        return texture;
      }
      MaterialVariantId material = data.get(ModelProperties.MATERIAL);
      if (material == null || IMaterial.UNKNOWN_ID.equals(material) || slots.isEmpty()) {
        return fallback;
      }
      BlockStateModelPart part = cache.computeIfAbsent(material, this::bakeMaterial);
      cacheMaterialParticle(level, pos, material);
      return material;
    }

    @Override
    public net.minecraft.client.resources.model.sprite.Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      ModelData data = modelData(level, pos);
      Block texture = data.get(RetexturedHelper.BLOCK_PROPERTY);
      if (texture != null && texture != Blocks.AIR && !slots.isEmpty()) {
        List<BlockStateModelPart> parts = blockCache.computeIfAbsent(texture, this::bakeTexture);
        cacheBlockParticle(level, pos, texture);
        return parts.getFirst().particleMaterial();
      }
      MaterialVariantId material = data.get(ModelProperties.MATERIAL);
      if (material == null || IMaterial.UNKNOWN_ID.equals(material) || slots.isEmpty()) {
        return fallback.particleMaterial();
      }
      BlockStateModelPart part = cache.computeIfAbsent(material, this::bakeMaterial);
      cacheMaterialParticle(level, pos, material);
      return part.particleMaterial();
    }

    private void cacheBlockParticle(BlockAndTintGetter level, BlockPos pos, Block texture) {
      TextureAtlasSprite sprite = blockParticleSprites.get(texture);
      if (sprite != null) {
        slimeknights.tconstruct.client.DynamicTableParticleExtensions.cacheParticleSprite(level, pos, sprite, -1);
      }
    }

    private void cacheMaterialParticle(BlockAndTintGetter level, BlockPos pos, MaterialVariantId material) {
      TextureAtlasSprite sprite = particleSprites.get(material);
      if (sprite != null) {
        slimeknights.tconstruct.client.DynamicTableParticleExtensions.cacheParticleSprite(
          level, pos, sprite, particleColors.getOrDefault(material, -1));
      }
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
      ModelData data = modelData(level, pos);
      Block texture = data.get(RetexturedHelper.BLOCK_PROPERTY);
      if (texture != null && texture != Blocks.AIR && !slots.isEmpty()) {
        return blockCache.computeIfAbsent(texture, this::bakeTexture).stream()
          .mapToInt(BlockStateModelPart::materialFlags).reduce(0, (left, right) -> left | right);
      }
      MaterialVariantId material = data.get(ModelProperties.MATERIAL);
      return material == null || IMaterial.UNKNOWN_ID.equals(material) || slots.isEmpty()
             ? fallback.materialFlags() : cache.computeIfAbsent(material, this::bakeMaterial).materialFlags();
    }

    /** Bakes the anvil-style variant using the block supplied by the block entity. */
    private List<BlockStateModelPart> bakeTexture(Block texture) {
      if (geometry == null) {
        return List.of(fallback);
      }
      List<Material> materials = MaterialBlockTextureHelper.getMaterials(texture);
      materials = materials.stream().map(textureMaterial -> MaterialBlockTextureHelper.opaque(textureMaterial,
        value -> baker.materials().get(value, resolved).sprite())).toList();
      blockParticleSprites.put(texture, baker.materials().get(materials.getFirst(), resolved).sprite());
      List<BlockStateModelPart> parts = new ArrayList<>(materials.size());
      for (Material material : materials) {
        Map<String,Material> replacements = new HashMap<>();
        for (String slot : slots) {
          if (baseTextures.getMaterial(slot) != null) {
            replacements.put(slot, material);
          }
        }
        if (!replacements.isEmpty()) {
          parts.add(bake(copyElements(geometry.elements(), face -> face), replacements));
        }
      }
      return parts.isEmpty() ? List.of(fallback) : List.copyOf(parts);
    }

    private BlockStateModelPart bakeMaterial(MaterialVariantId material) {
      if (geometry == null) {
        return fallback;
      }
      Optional<MaterialRenderInfo> info = MaterialRenderInfoLoader.INSTANCE.getRenderInfo(material);
      if (info.isEmpty()) {
        return fallback;
      }
      Map<String,Material> replacements = new HashMap<>();
      Map<String,ExtraFaceData> tints = new HashMap<>();
      int particleColor = -1;
      Function<Material,net.minecraft.client.renderer.texture.TextureAtlasSprite> spriteGetter = base -> baker.materials().get(base, resolved).sprite();
      for (String slot : slots) {
        Material base = baseTextures.getMaterial(slot);
        if (base == null) {
          continue;
        }
        MaterialRenderInfo.TintedSprite sprite = info.get().getSprite(base, spriteGetter);
        replacements.put(slot, new Material(sprite.sprite().contents().name()));
        tints.put(slot, new ExtraFaceData(sprite.color() == -1 ? 0xFFFFFFFF : sprite.color(), sprite.emissivity(), true));
        if ("particle".equals(slot)) {
          particleSprites.put(material, sprite.sprite());
          particleColor = sprite.color();
        }
      }
      if (replacements.isEmpty()) {
        return fallback;
      }
      particleColors.put(material, particleColor);
      List<CuboidModelElement> elements = copyElements(geometry.elements(), face -> {
        ExtraFaceData tint = tints.get(slot(face.texture()));
        return copyFace(face, tint);
      });
      return bake(elements, replacements);
    }
  }
}
