package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.Minecraft;

/** NeoForge 兼容层：注入到 {@link net.minecraft.client.gui.screens.Screen} 的扩展。 */
public interface IScreenExtension {
  /** 返回客户端实例（NeoForge 在 Screen 上提供的便捷方法）。 */
  default Minecraft getMinecraft() {
    return Minecraft.getInstance();
  }
}
