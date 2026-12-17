package cn.neoforged.neoforge.event;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.tags.TagKey;
import cn.neoforged.neoforge.common.conditions.ICondition;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/** NeoForge 兼容层：服务端重载监听器注册事件。 */
public class AddServerReloadListenersEvent extends SortedReloadListenerEvent {
  @Nullable
  private final ReloadableServerResources serverResources;
  private final HolderLookup.Provider registryLookup;

  public AddServerReloadListenersEvent(ReloadableServerResources serverResources) {
    this(serverResources, serverResources != null ? serverResources.fullRegistries().lookup() : RegistryAccess.EMPTY);
  }

  public AddServerReloadListenersEvent(HolderLookup.Provider registryLookup) {
    this(null, registryLookup);
  }

  private AddServerReloadListenersEvent(@Nullable ReloadableServerResources serverResources,
                                        HolderLookup.Provider registryLookup) {
    this.serverResources = serverResources;
    this.registryLookup = registryLookup;
  }

  @Nullable
  public ReloadableServerResources getServerResources() {
    return serverResources;
  }

  public ICondition.IContext getConditionContext() {
    return new ICondition.IContext() {
      @Override
      public <T> boolean isTagLoaded(TagKey<T> key) {
        return registryLookup.lookup(key.registry()).flatMap(registry -> registry.get(key)).isPresent();
      }

      @Override
      @SuppressWarnings("unchecked")
      public <T> Collection<Holder<T>> getTag(TagKey<T> key) {
        return registryLookup.lookup(key.registry())
          .flatMap(registry -> registry.get(key))
          .<Collection<Holder<T>>>map(tag -> tag.stream().toList())
          .orElse(List.of());
      }

      @Override
      public HolderGetter.Provider registries() {
        return registryLookup;
      }
    };
  }

  public HolderLookup.Provider getRegistryLookup() {
    return registryLookup;
  }
}
