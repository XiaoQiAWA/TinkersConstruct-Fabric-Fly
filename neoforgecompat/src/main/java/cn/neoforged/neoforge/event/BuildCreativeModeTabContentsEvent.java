package cn.neoforged.neoforge.event;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.bus.api.Event;

/**
 * NeoForge 兼容层：创造模式标签页内容构建事件。
 *
 * <p>Fabric 上由 {@code CreativeTabBridge} 通过 {@code CreativeModeTabEvents.MODIFY_OUTPUT_ALL} 触发。</p>
 */
public class BuildCreativeModeTabContentsEvent extends Event implements  CreativeModeTab.Output {
  private final ResourceKey<CreativeModeTab> tabKey;
  private final CreativeModeTab.Output output;
  private final CreativeModeTab.ItemDisplayParameters parameters;

  public BuildCreativeModeTabContentsEvent(ResourceKey<CreativeModeTab> tabKey, CreativeModeTab.Output output,
                                           CreativeModeTab.ItemDisplayParameters parameters) {
    this.tabKey = tabKey;
    this.output = output;
    this.parameters = parameters;
  }

  public ResourceKey<CreativeModeTab> getTabKey() {
    return tabKey;
  }

  public FeatureFlagSet getFlags() {
    return parameters == null ? FeatureFlagSet.of() : parameters.enabledFeatures();
  }

  public CreativeModeTab.ItemDisplayParameters getParameters() {
    return parameters;
  }

  public boolean hasPermissions() {
    return parameters != null && parameters.hasPermissions();
  }

  @Override
  public void accept(ItemStack stack, CreativeModeTab.TabVisibility visibility) {
    output.accept(stack, visibility);
  }
}
