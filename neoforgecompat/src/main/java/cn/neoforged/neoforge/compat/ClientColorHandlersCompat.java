package cn.neoforged.neoforge.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import cn.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/**
 * 方块染色注册桥接。
 *
 * <p>NeoForge 在客户端构造 {@link BlockColors} 后广播 {@link RegisterColorHandlersEvent.BlockTintSources}。
 * 兼容层早期在注册表冻结时就尝试广播，但那时 {@link Minecraft} 实例尚不存在，无法拿到 {@code BlockColors}，
 * 模组注册的染色源会被直接丢弃（表现为粘液岛树叶/草方块不上色）。</p>
 *
 * <p>这里改为在 {@link Minecraft} 构造完成、首次资源加载之前广播一次。</p>
 */
public final class ClientColorHandlersCompat {
  private static boolean posted;

  private ClientColorHandlersCompat() {}

  /** 在 {@link Minecraft} 构造结束时调用，确保染色源在模型烘焙前完成注册。 */
  public static void postIfNeeded(Minecraft minecraft) {
    if (posted) {
      return;
    }
    posted = true;
    BlockColors blockColors = minecraft.getBlockColors();
    if (blockColors == null) {
      return;
    }
    NeoForgeRegistrationBridge.post(new RegisterColorHandlersEvent.BlockTintSources(blockColors));
  }
}
