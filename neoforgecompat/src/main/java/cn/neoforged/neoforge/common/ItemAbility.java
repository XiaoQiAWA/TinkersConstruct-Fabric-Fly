package cn.neoforged.neoforge.common;

import com.mojang.serialization.Codec;

/** NeoForge 兼容层：物品工具能力。 */
public final class ItemAbility {
  public static final Codec<ItemAbility> CODEC = Codec.STRING.xmap(ItemAbility::get, ItemAbility::name);

  private final String name;

  private ItemAbility(String name) {
    this.name = name;
  }

  public static ItemAbility get(String name) {
    return new ItemAbility(name);
  }

  public String name() {
    return name;
  }

  @Override
  public boolean equals(Object obj) {
    return obj instanceof ItemAbility other && other.name.equals(name);
  }

  @Override
  public int hashCode() {
    return name.hashCode();
  }

  @Override
  public String toString() {
    return name;
  }
}
