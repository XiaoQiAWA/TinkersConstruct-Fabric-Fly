package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import cn.neoforged.neoforge.common.extensions.IItemExtension;
import cn.neoforged.neoforge.common.extensions.IItemStackExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 运行期把 NeoForge 的物品栈扩展接口挂到原版物品栈上。 */
@Mixin(ItemStack.class)
public abstract class ItemStackExtensionMixin implements IItemStackExtension {
  /**
   * 兼容层：把 NeoForge 的 {@code Item#onItemUseFirst} 接回物品使用流程。
   *
   * <p>NeoForge 在 {@code ItemStack#useOn} 的冒险模式判定之后、正式使用物品之前调用
   * {@code onItemUseFirst}，物品返回非 {@code PASS} 时直接作为结果并跳过后续逻辑。
   * 匠魂工具的方块交互前置钩子（{@code BLOCK_INTERACT#beforeBlockUse}，例如斧头剥皮、
   * 铲子铺路、锄头耕地、剪刀采集）全部依赖这个入口。</p>
   *
   * <p>这里直接走物品级扩展，不在物品栈扩展上声明同名默认方法，
   * 避免与其他模组（如 Sophisticated Core）注入的同名默认方法冲突。</p>
   */
  @Inject(
    method = "useOn",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;copy()Lnet/minecraft/world/item/ItemStack;"),
    cancellable = true)
  private void neocompat$onItemUseFirst(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
    ItemStack self = (ItemStack) (Object) this;
    InteractionResult result = ((IItemExtension) self.getItem()).onItemUseFirst(self, context);
    if (result != InteractionResult.PASS) {
      cir.setReturnValue(result);
    }
  }
}
