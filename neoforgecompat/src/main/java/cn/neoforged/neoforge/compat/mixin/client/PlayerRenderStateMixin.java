package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.renderer.state.level.PlayerRenderState;
import cn.neoforged.neoforge.client.extensions.IPlayerRenderStateExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期给玩家渲染状态补上自定义液体覆盖层。 */
@Mixin(PlayerRenderState.class)
public abstract class PlayerRenderStateMixin implements IPlayerRenderStateExtension {
}
