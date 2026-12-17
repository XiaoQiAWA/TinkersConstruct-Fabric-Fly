package cn.neoforged.neoforge.data.event;

import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import cn.neoforged.bus.api.Event;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** NeoForge 兼容层：数据生成事件。 */
public abstract class GatherDataEvent extends Event {
  private final Generator generator;

  protected GatherDataEvent(Generator generator) {
    this.generator = generator;
  }

  public Generator getGenerator() {
    return generator;
  }

  /** 添加提供器并返回它。 */
  public <T extends DataProvider> T addProvider(T provider) {
    generator.addProvider(provider);
    return provider;
  }

  /** 使用当前输出目录创建提供器并注册。 */
  public <T extends DataProvider> T createProvider(DataProviderFromOutput<T> builder) {
    return addProvider(builder.create(generator.getPackOutput()));
  }

  /** 使用当前输出目录与注册表查询创建提供器并注册。 */
  public <T extends DataProvider> T createProvider(DataProviderFromOutputLookup<T> builder) {
    return addProvider(builder.create(generator.getPackOutput(), getLookupProvider()));
  }

  /** 同时创建方块与物品标签提供器，物品侧可复用方块标签内容。 */
  public void createBlockAndItemTags(DataProviderFromOutputLookup<? extends TagsProvider<Block>> blockTagsProvider,
                                     ItemTagsProvider itemTagsProvider) {
    TagsProvider<Block> blockTags = addProvider(blockTagsProvider.create(generator.getPackOutput(), getLookupProvider()));
    addProvider(itemTagsProvider.create(generator.getPackOutput(), getLookupProvider(), blockTags.contentsGetter()));
  }

  /** 读取模组资源，用于校验标签里的可选引用。 */
  public ResourceManager getResourceManager(PackType packType) {
    if (packType == PackType.CLIENT_RESOURCES) {
      if (Minecraft.getInstance() != null && Minecraft.getInstance().getResourceManager() != null) {
        return Minecraft.getInstance().getResourceManager();
      }
      // 数据生成在 Minecraft 构造期间启动，此时资源管理器尚未建立，
      // 需要手动用原版客户端资源包拼一个，否则读不到原版贴图。
      return CompatResourceManagers.clientResources();
    }
    return CompatResourceManagers.serverData();
  }

  /** 数据生成时可用的注册表查询。 */
  public abstract CompletableFuture<HolderLookup.Provider> getLookupProvider();

  /** 与 NeoForge 命名一致的注册表查询别名。 */
  public CompletableFuture<HolderLookup.Provider> getReloadableLookupProvider() {
    return getLookupProvider();
  }

  @FunctionalInterface
  public interface DataProviderFromOutput<T extends DataProvider> {
    T create(PackOutput output);
  }

  @FunctionalInterface
  public interface DataProviderFromOutputLookup<T extends DataProvider> {
    T create(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider);
  }

  @FunctionalInterface
  public interface ItemTagsProvider {
    TagsProvider<Item> create(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                              CompletableFuture<TagsProvider.TagLookup<Block>> contentsGetter);
  }

  /** 数据生成客户端事件。 */
  public static class Client extends GatherDataEvent {
    public Client(Generator generator) {
      super(generator);
    }

    @Override
    public CompletableFuture<HolderLookup.Provider> getLookupProvider() {
      return CompletableFuture.completedFuture(net.minecraft.core.RegistryAccess.EMPTY);
    }
  }

  /** 数据生成服务端事件。 */
  public static class Server extends GatherDataEvent {
    private final CompletableFuture<HolderLookup.Provider> lookupProvider;

    public Server(Generator generator, CompletableFuture<HolderLookup.Provider> lookupProvider) {
      super(generator);
      this.lookupProvider = lookupProvider;
    }

    public CompletableFuture<HolderLookup.Provider> getWorldLookupProvider() {
      return lookupProvider;
    }

    @Override
    public CompletableFuture<HolderLookup.Provider> getLookupProvider() {
      return lookupProvider;
    }
  }

  /** 供 Fabric 数据生成入口使用的生成器。 */
  public static class Generator extends DataGenerator {
    private final PackOutput packOutput;
    private final List<DataProvider> providers = new ArrayList<>();

    public Generator(Path path) {
      super(path);
      this.packOutput = new PackOutput(path);
    }

    public PackOutput getPackOutput() {
      return packOutput;
    }

    public List<DataProvider> getProviders() {
      return List.copyOf(providers);
    }

    public void addProvider(DataProvider provider) {
      providers.add(provider);
    }

    @Override
    public void run() {
      // 由 Fabric 数据生成入口负责真正写出文件。
    }
  }
}
