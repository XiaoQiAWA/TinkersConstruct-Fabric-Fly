package cn.neoforged.neoforge.compat;

import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.neoforge.client.event.ExtractBlockScreenEffectEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/** 兼容层：客户端屏幕覆盖层（方块/液体/火焰）事件触发工具。 */
public final class ClientScreenEffectCompat {
  private ClientScreenEffectCompat() {
  }

  /**
   * 广播 {@code ExtractBlockScreenEffectEvent}。
   *
   * @return {@code true} 表示事件被取消，调用方应跳过原版覆盖层
   */
  public static boolean extractBlockScreenEffect(LocalPlayer player, PlayerRenderState renderState, BlockPos pos,
                                                 BlockState state, Camera camera, float worldPartialTick,
                                                 float playerPartialTick, ExtractBlockScreenEffectEvent.OverlayType type) {
    ExtractBlockScreenEffectEvent event = new ExtractBlockScreenEffectEvent(
      player, renderState, pos, state, camera, worldPartialTick, playerPartialTick, type);
    NeoForgeRegistrationBridge.post(event);
    return event.isCanceled();
  }
}
