package slimeknights.tconstruct.common.data;

import cn.neoforged.fml.ModContainer;
import cn.neoforged.neoforge.data.event.DatapackRegistryGathererImpl;
import cn.neoforged.neoforge.data.event.GatherDataEvent;
import cn.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataProvider;
import slimeknights.tconstruct.TConstruct;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

/**
 * 匠魂的 Fabric 数据生成入口。
 *
 * <p>匠魂的数据提供器与数据包注册表条目都注册在 NeoForge 的
 * {@link GatherDataRegistryEntriesEvent} 与 {@link GatherDataEvent} 上，
 * 这里依次广播事件并把收集到的内容交给 Fabric 的数据生成器。</p>
 */
public final class TConstructDataGenerator implements DataGeneratorEntrypoint {
  @Override
  public void onInitializeDataGenerator(FabricDataGenerator generator) {
    FabricDataGenerator.Pack pack = generator.createPack();
    Path output = generator.vanillaPackOutput.getOutputFolder();
    GatherDataEvent.Generator dataGenerator = new GatherDataEvent.Generator(output);
    ModContainer container = FabricLoader.getInstance()
      .getModContainer(TConstruct.MOD_ID)
      .map(ModContainer::new)
      .orElseThrow(() -> new IllegalStateException("Missing Tinkers Construct mod container"));

    // 数据包注册表条目（配方、战利品表、世界生成、伤害类型等）
    HolderLookup.Provider baseRegistries = generator.getRegistries().join();
    DatapackRegistryGathererImpl gatherer = new DatapackRegistryGathererImpl(output, baseRegistries, TConstruct.MOD_ID);
    NeoForgeRegistrationBridge.getOrCreateModBus()
      .post(new GatherDataRegistryEntriesEvent(container, gatherer));
    HolderLookup.Provider lookupProvider = gatherer.build();

    // 普通数据提供器（标签、模型、语言文件等）
    NeoForgeRegistrationBridge.getOrCreateModBus()
      .post(new GatherDataEvent.Server(dataGenerator, CompletableFuture.completedFuture(lookupProvider)));
    NeoForgeRegistrationBridge.getOrCreateModBus()
      .post(new GatherDataEvent.Client(dataGenerator));

    gatherer.generate();
    for (DataProvider provider : dataGenerator.getProviders()) {
      FabricDataGenerator.Pack.Factory<DataProvider> factory = ignored -> provider;
      pack.addProvider(factory);
    }
  }
}
