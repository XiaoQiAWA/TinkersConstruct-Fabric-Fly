package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.gui.screens.Screen;
import cn.neoforged.neoforge.client.extensions.IScreenExtension;
import org.spongepowered.asm.mixin.Mixin;

/** 兼容层：运行期把 {@link IScreenExtension} 挂到 {@link Screen} 上。 */
@Mixin(Screen.class)
public abstract class ScreenExtensionMixin implements IScreenExtension {
}
