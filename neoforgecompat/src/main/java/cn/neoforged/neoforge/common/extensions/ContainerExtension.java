package cn.neoforged.neoforge.common.extensions;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * NeoForge 兼容层：注入到 {@link Container} 的扩展，用于事务式的容器操作。
 */
public interface ContainerExtension {
  private Container self() {
    return (Container) this;
  }

  /** {@link Container#setItem} 的扩展：事务内可延迟非事务性副作用。 */
  default void setItem(int slot, ItemStack stack, boolean insideTransaction) {
    self().setItem(slot, stack);
  }

  /** 事务内成功转移后立即执行，逻辑必须支持回滚。 */
  default void onTransfer(int slot, int amountChange, TransactionContext transaction) {
  }
}
