package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.SharedConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.ItemActivation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Continuation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableObject;
import org.apache.commons.lang3.tuple.Pair;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import cn.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import cn.neoforged.neoforge.client.event.ExtractBlockScreenEffectEvent;
import cn.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import cn.neoforged.neoforge.compat.ClientBlockOutlineCompat;
import cn.neoforged.neoforge.compat.ClientScreenEffectCompat;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/**
 * 兼容层：把 NeoForge 的关卡渲染状态提取事件桥接到原版 {@link LevelExtractor}。
 *
 * <p>对应 NeoForge 对 {@code LevelExtractor} 的补丁：
 * 在轮廓提取时广播 {@code ExtractBlockOutlineRenderStateEvent}，
 * 在玩家渲染状态提取时广播 {@code ExtractBlockScreenEffectEvent}，
 * 并在整帧提取结束时广播 {@code ExtractLevelRenderStateEvent}。</p>
 */
@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
  @Shadow
  @Final
  private Minecraft minecraft;

  @Shadow
  @Nullable
  private ClientLevel level;

  @Shadow
  @Final
  private LevelRenderState levelRenderState;

  @Shadow
  protected abstract EntityRenderState extractEntity(Entity entity, float partialTickTime);

  /** 整帧关卡渲染状态提取完毕后广播 {@code ExtractLevelRenderStateEvent}。 */
  @Inject(method = "extract", at = @At("TAIL"))
  private void neocompat$fireExtractLevelRenderState(DeltaTracker deltaTracker, Camera camera, float worldPartialTicks,
                                                      CallbackInfo ci) {
    NeoForgeRegistrationBridge.post(new ExtractLevelRenderStateEvent(
      (LevelExtractor) (Object) this,
      this.levelRenderState,
      this.minecraft.gameRenderer.gameRenderState().optionsRenderState,
      this.level,
      camera,
      camera.getCullFrustum(),
      deltaTracker
    ));
  }

  /** 方块轮廓提取：广播 {@code ExtractBlockOutlineRenderStateEvent} 并支持取消与自定义渲染器。 */
  @WrapMethod(method = "extractBlockOutline")
  private void neocompat$extractBlockOutline(Camera camera, LevelRenderState renderState, Operation<Void> original) {
    renderState.blockOutlineRenderState = null;
    ClientBlockOutlineCompat.reset();
    if (this.minecraft.hitResult instanceof BlockHitResult blockHitResult
        && blockHitResult.getType() != HitResult.Type.MISS) {
      BlockPos pos = blockHitResult.getBlockPos();
      BlockState state = this.level.getBlockState(pos);
      if (!state.isAir() && this.level.getWorldBorder().isWithinBounds(pos)) {
        BlockStateModel blockStateModel = this.minecraft.getModelManager().getBlockStateModelSet().get(state);
        boolean isBlockTranslucent = blockStateModel.hasMaterialFlag(1);
        boolean highContrast = this.minecraft.options.highContrastBlockOutline().get();
        CollisionContext context = CollisionContext.of(camera.entity());
        ExtractBlockOutlineRenderStateEvent event = new ExtractBlockOutlineRenderStateEvent(
          (LevelExtractor) (Object) this, this.level, pos, state, blockHitResult, context,
          isBlockTranslucent, highContrast, camera, renderState);
        NeoForgeRegistrationBridge.post(event);
        if (event.isCanceled()) {
          return;
        }
        VoxelShape shape = state.getShape(this.level, pos, context);
        BlockOutlineRenderState outlineState;
        if (SharedConstants.DEBUG_SHAPES) {
          VoxelShape collisionShape = state.getCollisionShape(this.level, pos, context);
          VoxelShape occlusionShape = state.getOcclusionShape();
          VoxelShape interactionShape = state.getInteractionShape(this.level, pos);
          outlineState = new BlockOutlineRenderState(
            pos, isBlockTranslucent, highContrast, shape, collisionShape, occlusionShape, interactionShape);
        } else {
          outlineState = new BlockOutlineRenderState(pos, isBlockTranslucent, highContrast, shape);
        }
        renderState.blockOutlineRenderState = outlineState;
        ClientBlockOutlineCompat.attach(outlineState, event.getCustomRenderers());
      }
    }
  }

  /** 玩家渲染状态提取：广播方块/液体/火焰屏幕覆盖层事件（与 NeoForge 补丁一致）。 */
  @WrapMethod(method = "extractPlayerState")
  private void neocompat$extractPlayerState(Camera camera, DeltaTracker deltaTracker, float worldPartialTicks,
                                            PlayerRenderState state, Operation<Void> original) {
    state.reset();
    LocalPlayer player = this.minecraft.player;
    if (player != null && this.level != null) {
      state.hasPlayer = true;
      float playerPartialTick = deltaTracker.getGameTimeDeltaPartialTick(!this.level.tickRateManager().isEntityFrozen(player));
      if (this.extractEntity(player, playerPartialTick) instanceof AvatarRenderState avatarRenderState) {
        state.avatarRenderState = avatarRenderState;
        player.firstPersonHandsAndItems().extractRenderState(player, playerPartialTick, state.firstPersonHandsAndItems);
        state.portalEffectIntensity = Mth.lerp(worldPartialTicks, player.oPortalEffectIntensity, player.portalEffectIntensity);
        state.nauseaEffectIntensity = player.getEffectBlendFactor(MobEffects.NAUSEA, worldPartialTicks);
        state.spinningEffectAngle = player.getSpinningEffectAngle(worldPartialTicks);
        state.isUnderWater = player.isUnderWater();
        state.eyePositionY = player.getEyePosition(worldPartialTicks).y;
        if (player.itemActivation().isActive()) {
          ItemActivation activation = player.itemActivation();
          PlayerRenderState.ItemActivationRenderState activationState = new PlayerRenderState.ItemActivationRenderState(
            activation.item().copy(), activation.ticks(), activation.offX(), activation.offY()
          );
          this.minecraft.getItemModelResolver().updateForTopItem(
            activationState.itemState, activationState.item, ItemDisplayContext.FIXED, this.level, null, 0);
          state.itemActivation = activationState;
        }

        if (!(camera.entity() instanceof LivingEntity livingEntity && livingEntity.isSleeping())) {
          Pair<BlockState, BlockPos> stateAndPos = neocompat$getViewBlockingStateAndPos(player, camera.getCullFrustum());
          if (stateAndPos != null) {
            BlockState viewBlockingState = stateAndPos.getLeft();
            boolean canceled = ClientScreenEffectCompat.extractBlockScreenEffect(
              player, state, stateAndPos.getRight(), viewBlockingState, camera, worldPartialTicks, playerPartialTick,
              ExtractBlockScreenEffectEvent.OverlayType.BLOCK);
            if (!canceled) {
              TextureAtlasSprite sprite = this.minecraft.getModelManager().getBlockStateModelSet()
                .getParticleMaterial(viewBlockingState).sprite();
              state.blockOverlay = new PlayerRenderState.BlockOverlay(
                sprite.atlasLocation(), sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1()
              );
            }
          }

          if (this.minecraft.options.getCameraType().isFirstPerson()) {
            state.isEyeInWater = player.isEyeInFluid(FluidTags.WATER);
            state.isOnFire = player.isOnFire();
            if (state.isEyeInWater && !ClientScreenEffectCompat.extractBlockScreenEffect(
              player, state, BlockPos.containing(player.getEyePosition()), Blocks.WATER.defaultBlockState(),
              camera, worldPartialTicks, playerPartialTick, ExtractBlockScreenEffectEvent.OverlayType.WATER)) {
              BlockPos eyePos = BlockPos.containing(player.getEyePosition());
              float brightness = Lightmap.getBrightness(player.level().dimensionType(),
                player.level().getMaxLocalRawBrightness(eyePos));
              state.waterOverlay = new PlayerRenderState.WaterOverlay(
                ARGB.colorFromFloat(0.1F, brightness, brightness, brightness), -player.getYRot() / 64.0F, player.getXRot() / 64.0F
              );
            }
            if (state.isOnFire) {
              ClientScreenEffectCompat.extractBlockScreenEffect(
                player, state, player.blockPosition(), Blocks.FIRE.defaultBlockState(),
                camera, worldPartialTicks, playerPartialTick, ExtractBlockScreenEffectEvent.OverlayType.FIRE);
            }
          }
        }
      } else {
        throw new IllegalStateException("Expected an AvatarRenderState for the local player");
      }
    }
  }

  /** 同时返回挡住视线的方块状态与位置（对应 NeoForge 的 {@code getViewBlockingStateAndPos}）。 */
  @Nullable
  private static Pair<BlockState, BlockPos> neocompat$getViewBlockingStateAndPos(LocalPlayer player, Frustum frustum) {
    if (player.noPhysics) {
      return null;
    }
    AABB nearPlaneBB = frustum.getNearPlaneBounds().move(frustum.getCamX(), frustum.getCamY(), frustum.getCamZ());
    MutableObject<Pair<BlockState, BlockPos>> outState = new MutableObject<>();
    player.level().findBlocksIn(nearPlaneBB)
      .filterState(state -> state.getRenderShape() != RenderShape.INVISIBLE)
      .forEachUntil((pos, state) -> {
        if (state.isViewBlocking(player.level(), pos, nearPlaneBB)) {
          outState.setValue(Pair.of(state, pos.immutable()));
          return Continuation.ABORT;
        }
        return Continuation.CONTINUE;
      });
    return outState.getValue();
  }
}
