package cn.neoforged.neoforge.compat;

import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;

/** 传送事件兼容辅助：在同一次传送/消耗调用链中传递上下文。 */
public final class TeleportCompat {
  private TeleportCompat() {
  }

  private static final ThreadLocal<ItemStack> CONSUMED_STACK = new ThreadLocal<>();
  private static final ThreadLocal<Boolean> TELEPORT_CANCELED = new ThreadLocal<>();

  public static ItemStack currentConsumedStack() {
    ItemStack stack = CONSUMED_STACK.get();
    return stack == null ? ItemStack.EMPTY : stack;
  }

  public static boolean withConsumedStack(ItemStack stack, Supplier<Boolean> action) {
    ItemStack previous = CONSUMED_STACK.get();
    CONSUMED_STACK.set(stack);
    try {
      return action.get();
    } finally {
      if (previous == null) {
        CONSUMED_STACK.remove();
      } else {
        CONSUMED_STACK.set(previous);
      }
    }
  }

  public static void markTeleportCanceled() {
    TELEPORT_CANCELED.set(Boolean.TRUE);
  }

  public static boolean consumeTeleportCanceled() {
    Boolean canceled = TELEPORT_CANCELED.get();
    if (canceled != null) {
      TELEPORT_CANCELED.remove();
      return canceled;
    }
    return false;
  }
}
