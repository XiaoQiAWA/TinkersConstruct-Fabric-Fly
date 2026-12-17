package cn.neoforged.neoforge.common.loot;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

/** NeoForge 兼容层：战利品修改器基类。 */
public abstract class LootModifier implements IGlobalLootModifier {
  protected final Optional<Holder<LootItemCondition>> condition;
  protected final int priority;

  protected LootModifier(Optional<Holder<LootItemCondition>> condition, int priority) {
    this.condition = condition;
    this.priority = priority;
  }

  protected LootModifier(LootItemCondition[] conditions, int priority) {
    this(Optional.empty(), priority);
  }

  @Override
  public final ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
    return condition.isEmpty() || condition.get().value().test(context)
      ? doApply(generatedLoot, context)
      : generatedLoot;
  }

  @Override
  public int priority() {
    return priority;
  }

  protected abstract ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context);

  @Override
  public abstract MapCodec<? extends IGlobalLootModifier> codec();
}
