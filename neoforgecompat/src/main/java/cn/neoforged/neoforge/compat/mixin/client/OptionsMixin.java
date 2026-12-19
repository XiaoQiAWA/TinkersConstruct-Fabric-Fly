package cn.neoforged.neoforge.compat.mixin.client;

import java.io.File;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import cn.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在 {@link Options#load()} 之前广播 {@code RegisterKeyMappingsEvent}，
 * 确保 Fabric 的键位初始化钩子在 load() 头部构建按键数组时能看到新注册的键位。
 */
@Mixin(Options.class)
public abstract class OptionsMixin {
  @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;load()V", shift = At.Shift.BEFORE))
  private void neocompat$fireRegisterKeyMappings(Minecraft minecraft, File workingDirectory, CallbackInfo ci) {
    Options self = (Options) (Object) this;
    RegisterKeyMappingsEvent event = new RegisterKeyMappingsEvent(self);
    NeoForgeRegistrationBridge.getOrCreateModBus().post(event);
    event.sortAndStoreCategories(KeyMapping.Category.SORT_ORDER);
  }
}
