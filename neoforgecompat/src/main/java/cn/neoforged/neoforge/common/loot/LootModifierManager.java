package cn.neoforged.neoforge.common.loot;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import cn.neoforged.neoforge.compat.JsonResourceScanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 兼容层：全局战利品修改器（Global Loot Modifiers）管理器。
 *
 * <p>对应 NeoForge 的 {@code LootModifierManager}：数据重载时扫描
 * {@code data/<namespace>/loot_modifiers/**.json}，按优先级从高到低依次应用。</p>
 */
public final class LootModifierManager {
  private static final Logger LOGGER = LoggerFactory.getLogger("neoforgecompat/LootModifiers");
  private static final String FOLDER = "loot_modifiers";

  private static volatile LootModifierManager instance = new LootModifierManager();

  private final Map<Identifier, IGlobalLootModifier> registeredLootModifiers;
  private final List<IGlobalLootModifier> sortedModifiers;

  private LootModifierManager() {
    this(Map.of());
  }

  private LootModifierManager(Map<Identifier, IGlobalLootModifier> modifiers) {
    this.registeredLootModifiers = modifiers;
    this.sortedModifiers = modifiers.values().stream()
      .sorted(Comparator.comparingInt(glm -> -glm.priority())) // 高优先级先执行
      .toList();
  }

  /** 当前生效的管理器。 */
  public static LootModifierManager getInstance() {
    return instance;
  }

  /** 在数据包重载或服务器启动时重新扫描全局战利品修改器。 */
  public static void reload(ResourceManager manager, HolderLookup.Provider registries) {
    Map<Identifier, IGlobalLootModifier> modifiers = new LinkedHashMap<>();
    try {
      RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
      FileToIdConverter converter = FileToIdConverter.registry(
        ResourceKey.createRegistryKey(Identifier.withDefaultNamespace(FOLDER)));
      JsonResourceScanner.scanDirectory(manager, converter, ops, IGlobalLootModifier.DIRECT_CODEC, modifiers);
    } catch (Exception e) {
      LOGGER.error("Failed to load global loot modifiers", e);
    }
    instance = new LootModifierManager(Map.copyOf(modifiers));
    LOGGER.debug("Loaded {} global loot modifiers", modifiers.size());
  }

  /** 按优先级排序的全部修改器。 */
  public Iterable<IGlobalLootModifier> getSortedModifiers() {
    return sortedModifiers;
  }

  /** 查询修改器 ID。 */
  @Nullable
  public Identifier getId(IGlobalLootModifier modifier) {
    for (Map.Entry<Identifier, IGlobalLootModifier> entry : registeredLootModifiers.entrySet()) {
      if (entry.getValue() == modifier) {
        return entry.getKey();
      }
    }
    return null;
  }

  /** 按 ID 查询修改器。 */
  @Nullable
  public IGlobalLootModifier getModifier(Identifier id) {
    return registeredLootModifiers.get(id);
  }

  /** 对给定战利品表生成结果依次应用全部全局修改器，并记录当前查询的战利品表 ID。 */
  public static ObjectArrayList<ItemStack> modifyLoot(Identifier lootTableId, ObjectArrayList<ItemStack> generatedLoot,
                                                      LootContext context) {
    LootContextCompat.setQueriedLootTableId(context, lootTableId);
    LootModifierManager manager = instance;
    for (IGlobalLootModifier modifier : manager.getSortedModifiers()) {
      try {
        generatedLoot = modifier.apply(generatedLoot, context);
      } catch (Exception e) {
        LOGGER.error("Error applying global loot modifier {} for loot table {}!",
          manager.getId(modifier), lootTableId, e);
      }
    }
    return generatedLoot;
  }
}
