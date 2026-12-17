package cn.neoforged.neoforge.common.extensions;

import net.minecraft.world.item.Item;

import javax.annotation.Nullable;
import net.minecraft.world.level.Level;

/**
 * 兼容层：注入到 {@link Item.TooltipContext} 的 NeoForge 扩展。
 *
 * <p>原版上下文不再暴露等级对象；客户端通过 {@code Minecraft} 实例解析，
 * 专用服务器始终返回 {@code null}。</p>
 */
public interface ITooltipContextExtension {
  @Nullable
  default Level level() {
    return TooltipContextLevel.get();
  }

  /** 延迟加载的客户端访问器，避免服务端加载客户端类。 */
  final class TooltipContextLevel {
    private static final boolean CLIENT = cn.neoforged.fml.loading.FMLEnvironment.getDist() == cn.neoforged.api.distmarker.Dist.CLIENT;

    private TooltipContextLevel() {
    }

    @Nullable
    public static Level get() {
      return CLIENT ? ClientOnly.level() : null;
    }

    private static final class ClientOnly {
      @Nullable
      public static Level level() {
        return net.minecraft.client.Minecraft.getInstance().level;
      }
    }
  }
}
