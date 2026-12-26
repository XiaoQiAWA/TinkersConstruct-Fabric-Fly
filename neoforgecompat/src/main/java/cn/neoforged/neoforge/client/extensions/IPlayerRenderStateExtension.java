package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.renderer.state.level.PlayerRenderState;
import cn.neoforged.neoforge.client.CustomBlockScreenEffectRenderer;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 兼容层：注入到 {@link PlayerRenderState} 的 NeoForge 扩展。
 *
 * <p>原版渲染状态没有自定义覆盖层字段，这里用旁表保存。</p>
 */
public interface IPlayerRenderStateExtension {
  Map<PlayerRenderState, CustomBlockScreenEffectRenderer> CUSTOM_FLUID_OVERLAYS = new WeakHashMap<>();
  Map<PlayerRenderState, CustomBlockScreenEffectRenderer> CUSTOM_FIRE_OVERLAYS = new WeakHashMap<>();
  Map<PlayerRenderState, CustomBlockScreenEffectRenderer> CUSTOM_BLOCK_OVERLAYS = new WeakHashMap<>();

  /** 设置自定义液体覆盖层渲染器。 */
  default void setCustomFluidOverlayRenderer(@Nullable CustomBlockScreenEffectRenderer renderer) {
    put(CUSTOM_FLUID_OVERLAYS, renderer);
  }

  /** 获取自定义液体覆盖层渲染器。 */
  @Nullable
  default CustomBlockScreenEffectRenderer getCustomFluidOverlayRenderer() {
    return CUSTOM_FLUID_OVERLAYS.get((PlayerRenderState) this);
  }

  /** 设置自定义着火覆盖层渲染器。 */
  default void setCustomFireOverlayRenderer(@Nullable CustomBlockScreenEffectRenderer renderer) {
    put(CUSTOM_FIRE_OVERLAYS, renderer);
  }

  /** 获取自定义着火覆盖层渲染器。 */
  @Nullable
  default CustomBlockScreenEffectRenderer getCustomFireOverlayRenderer() {
    return CUSTOM_FIRE_OVERLAYS.get((PlayerRenderState) this);
  }

  /** 设置自定义方块覆盖层渲染器。 */
  default void setCustomBlockOverlayRenderer(@Nullable CustomBlockScreenEffectRenderer renderer) {
    put(CUSTOM_BLOCK_OVERLAYS, renderer);
  }

  /** 获取自定义方块覆盖层渲染器。 */
  @Nullable
  default CustomBlockScreenEffectRenderer getCustomBlockOverlayRenderer() {
    return CUSTOM_BLOCK_OVERLAYS.get((PlayerRenderState) this);
  }

  private void put(Map<PlayerRenderState, CustomBlockScreenEffectRenderer> map, @Nullable CustomBlockScreenEffectRenderer renderer) {
    PlayerRenderState self = (PlayerRenderState) this;
    if (renderer == null) {
      map.remove(self);
    } else {
      map.put(self, renderer);
    }
  }

  /** 供 Mixin 查询。 */
  @Nullable
  static CustomBlockScreenEffectRenderer customFluidOverlayOf(PlayerRenderState state) {
    return CUSTOM_FLUID_OVERLAYS.get(state);
  }

  /** 供 Mixin 查询。 */
  @Nullable
  static CustomBlockScreenEffectRenderer customFireOverlayOf(PlayerRenderState state) {
    return CUSTOM_FIRE_OVERLAYS.get(state);
  }

  /** 供 Mixin 查询。 */
  @Nullable
  static CustomBlockScreenEffectRenderer customBlockOverlayOf(PlayerRenderState state) {
    return CUSTOM_BLOCK_OVERLAYS.get(state);
  }

  /** 清空该渲染状态的全部自定义覆盖层（原版每帧 reset 时调用）。 */
  static void clearOverlays(PlayerRenderState state) {
    CUSTOM_FLUID_OVERLAYS.remove(state);
    CUSTOM_FIRE_OVERLAYS.remove(state);
    CUSTOM_BLOCK_OVERLAYS.remove(state);
  }
}
