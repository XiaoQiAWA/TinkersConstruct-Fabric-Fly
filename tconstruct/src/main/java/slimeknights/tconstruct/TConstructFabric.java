package slimeknights.tconstruct;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import cn.neoforged.fml.ModContainer;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/**
 * 匠魂在 Fabric 上的主入口。
 *
 * <p>NeoForge 版本由 {@code @Mod} 注解构造 {@link TConstruct}，Fabric 没有等效机制，
 * 因此这里手动传入兼容层的事件总线与模组容器。</p>
 */
public final class TConstructFabric implements ModInitializer {
  @Override
  public void onInitialize() {
    ModContainer container = FabricLoader.getInstance()
        .getModContainer(TConstruct.MOD_ID)
        .map(ModContainer::new)
        .orElseThrow(() -> new IllegalStateException("Missing Tinkers Construct mod container"));
    new TConstruct(NeoForgeRegistrationBridge.getOrCreateModBus(), container);
  }
}
