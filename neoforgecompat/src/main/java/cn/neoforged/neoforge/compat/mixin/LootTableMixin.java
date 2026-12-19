package cn.neoforged.neoforge.compat.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import cn.neoforged.neoforge.common.extensions.ILootTableExtension;
import cn.neoforged.neoforge.common.loot.LootModifierManager;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.Consumer;

/** 运行期给战利品表补上按名字查询池、战利品表 ID 以及全局战利品修改器（GLM）应用。 */
@Mixin(LootTable.class)
public abstract class LootTableMixin implements ILootTableExtension {
  /** 所有返回列表的抽取入口最终都会经过这个私有方法，在这里统一应用全局战利品修改器。 */
  @WrapMethod(method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;")
  @SuppressWarnings("unchecked")
  private ObjectArrayList<ItemStack> neocompat$applyGlobalLootModifiers(LootContext context,
                                                                        Operation<ObjectArrayList<ItemStack>> original) {
    ObjectArrayList<ItemStack> generated = original.call(context);
    LootTable self = (LootTable) (Object) this;
    return LootModifierManager.modifyLoot(self.getLootTableId(), generated, context);
  }

  /** 与 NeoForge 一致：直接把战利品交给 Consumer 的重载也走统一入口。 */
  @WrapMethod(method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;Ljava/util/function/Consumer;)V")
  private void neocompat$getRandomItems(LootParams params, Consumer<ItemStack> output, Operation<Void> original) {
    for (ItemStack stack : ((LootTable) (Object) this).getRandomItems(params)) {
      output.accept(stack);
    }
  }

  /** 带固定种子的 Consumer 重载同样走统一入口。 */
  @WrapMethod(method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V")
  private void neocompat$getRandomItemsSeeded(LootParams params, long seed, Consumer<ItemStack> output,
                                              Operation<Void> original) {
    for (ItemStack stack : ((LootTable) (Object) this).getRandomItems(params, seed)) {
      output.accept(stack);
    }
  }
}
