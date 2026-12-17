package slimeknights.mantle;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import cn.neoforged.fml.ModContainer;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/**
 * Mantle 的 Fabric 主入口。
 *
 * <p>NeoForge 版本由 {@code @Mod} 注解构造 {@link Mantle}，Fabric 没有等效机制，
 * 因此这里手动传入兼容层的事件总线与模组容器。</p>
 */
public final class MantleFabric implements ModInitializer {
  @Override
  public void onInitialize() {
    ModContainer container = FabricLoader.getInstance()
      .getModContainer(Mantle.modId)
      .map(ModContainer::new)
      .orElseThrow(() -> new IllegalStateException("Missing Mantle mod container"));
    new Mantle(NeoForgeRegistrationBridge.getOrCreateModBus(), container);
  }
}
