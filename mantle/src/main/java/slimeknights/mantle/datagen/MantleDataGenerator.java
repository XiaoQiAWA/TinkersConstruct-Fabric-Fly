package slimeknights.mantle.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.data.DataProvider;
import cn.neoforged.neoforge.data.event.GatherDataEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

import java.nio.file.Path;

/**
 * Mantle 的 Fabric 数据生成入口。
 *
 * <p>Mantle 的数据提供器注册在 NeoForge 的 {@code GatherDataEvent} 上，
 * 这里广播服务端事件并把收集到的提供器交给 Fabric 的数据生成器。</p>
 */
public final class MantleDataGenerator implements DataGeneratorEntrypoint {
  @Override
  public void onInitializeDataGenerator(FabricDataGenerator generator) {
    // Fabric 会执行所有模组的数据生成入口；只让目标模组真正生成，避免覆盖其他模组的产物。
    String activeMod = System.getProperty("fabric-api.datagen.modid");
    if (activeMod != null && !activeMod.equals("mantle")) {
      return;
    }
    FabricDataGenerator.Pack pack = generator.createPack();
    Path output = generator.vanillaPackOutput.getOutputFolder();
    GatherDataEvent.Generator dataGenerator = new GatherDataEvent.Generator(output);
    NeoForgeRegistrationBridge.getOrCreateModBus()
      .post(new GatherDataEvent.Server(dataGenerator, generator.getWorldRegistries()));
    NeoForgeRegistrationBridge.getOrCreateModBus()
      .post(new GatherDataEvent.Client(dataGenerator));
    for (DataProvider provider : dataGenerator.getProviders()) {
      FabricDataGenerator.Pack.Factory<DataProvider> factory = ignored -> provider;
      pack.addProvider(factory);
    }
  }
}
