package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.renderer.state.level.PlayerRenderState;
import cn.neoforged.neoforge.client.extensions.IPlayerRenderStateExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 运行期给玩家渲染状态补上自定义方块/液体/火焰覆盖层。 */
@Mixin(PlayerRenderState.class)
public abstract class PlayerRenderStateMixin implements IPlayerRenderStateExtension {
  /** 每帧重置渲染状态时同步清空旁表里记录的自定义覆盖层渲染器。 */
  @Inject(method = "reset", at = @At("TAIL"))
  private void neocompat$resetCustomOverlays(CallbackInfo ci) {
    IPlayerRenderStateExtension.clearOverlays((PlayerRenderState) (Object) this);
  }
}
