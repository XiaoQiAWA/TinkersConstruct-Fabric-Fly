package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.gui.Hud;
import cn.neoforged.neoforge.client.extensions.IHudExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 运行期给 HUD 补上状态条高度访问器。 */
@Mixin(Hud.class)
public abstract class HudMixin implements IHudExtension {
}
