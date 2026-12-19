package cn.neoforged.neoforge.capabilities;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** NeoForge 兼容层：物品能力。 */
public final class ItemCapability<T, C> {
  private final String name;
  private final Map<Item, ItemCapabilityProvider<T, C>> providers = new ConcurrentHashMap<>();

  public ItemCapability(String name) {
    this.name = name;
  }

  /** 创建无上下文参数的能力。 */
  public static <T> ItemCapability<T, Void> createVoid(net.minecraft.resources.Identifier name, Class<T> type) {
    return new ItemCapability<>(name.toString());
  }

  /** 创建带上下文参数的能力。 */
  public static <T, C> ItemCapability<T, C> create(net.minecraft.resources.Identifier name, Class<T> type, Class<C> contextType) {
    return new ItemCapability<>(name.toString());
  }

  public String getName() {
    return name;
  }

  /** 兼容层：运行期无法取得泛型实参，返回 Object.class 以便 {@code cast} 直接通过。 */
  @SuppressWarnings("unchecked")
  public Class<T> typeClass() {
    return (Class<T>) Object.class;
  }

  public void register(Item item, ItemCapabilityProvider<T, C> provider) {
    providers.put(item, provider);
  }

  /** 该物品是否已有显式注册的能力提供者（用于兜底注册避免覆盖模组条目）。 */
  public boolean hasProvider(Item item) {
    return providers.containsKey(item);
  }

  @Nullable
  public T getCapability(ItemStack stack, C context) {
    ItemCapabilityProvider<T, C> provider = providers.get(stack.getItem());
    return provider == null ? null : provider.getCapability(stack, context);
  }

  @Nullable
  public T getCapability(ItemStack stack) {
    return getCapability(stack, null);
  }

  @Override
  public String toString() {
    return "ItemCapability[" + name + "]";
  }
}
