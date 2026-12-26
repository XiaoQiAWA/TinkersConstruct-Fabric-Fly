package cn.neoforged.neoforge.compat;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import cn.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/** 兼容层：把 Fabric 创造模式标签页修改回调转发为 {@code BuildCreativeModeTabContentsEvent}。 */
public final class CreativeTabBridge {
  private static boolean registered;

  private CreativeTabBridge() {
  }

  public static void register() {
    if (registered) {
      return;
    }
    registered = true;
    CreativeModeTabEvents.MODIFY_OUTPUT_ALL.register((tab, output) -> {
      ResourceKey<CreativeModeTab> tabKey = BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).orElse(null);
      if (tabKey == null) {
        return;
      }
      CreativeModeTab.ItemDisplayParameters parameters = output.getContext();
      NeoForgeRegistrationBridge.post(new BuildCreativeModeTabContentsEvent(tabKey, output, parameters));
    });
  }
}
