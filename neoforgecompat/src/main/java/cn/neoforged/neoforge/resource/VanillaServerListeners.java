package cn.neoforged.neoforge.resource;

import net.minecraft.resources.Identifier;

/**
 * NeoForge 兼容层：原版服务端重载监听器的键，用于在排序事件中声明依赖。
 *
 * <p>兼容层不实现依赖排序，这里仅提供与原 API 同名的常量。</p>
 */
public final class VanillaServerListeners {
  public static final Identifier FUNCTIONS = Identifier.fromNamespaceAndPath("minecraft", "functions");

  public static final Identifier FIRST = FUNCTIONS;

  public static final Identifier LAST = FUNCTIONS;

  private VanillaServerListeners() {
  }
}
