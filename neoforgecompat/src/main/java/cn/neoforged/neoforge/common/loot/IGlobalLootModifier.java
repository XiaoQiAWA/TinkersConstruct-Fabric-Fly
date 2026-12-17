package cn.neoforged.neoforge.common.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

/** NeoForge 兼容层：全局战利品修改器。 */
public interface IGlobalLootModifier {
  int DEFAULT_PRIORITY = 1000;
  Codec<IGlobalLootModifier> DIRECT_CODEC = LootModifierCodecs.CODEC;

  ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context);

  MapCodec<? extends IGlobalLootModifier> codec();

  default int priority() {
    return DEFAULT_PRIORITY;
  }
}
