package cn.neoforged.neoforge.client.registries;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import cn.neoforged.neoforge.client.model.block.CustomBlockModelDefinition;
import cn.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

/**
 * NeoForge 兼容层：客户端注册表键。
 *
 * <p>这些注册表并不存在于原版，注册内容通过 {@code CustomRegistries} 保存，
 * 由模型加载器的分发逻辑读取。</p>
 */
public final class NeoForgeClientRegistries {
  public static final class Keys {
    public static final ResourceKey<Registry<MapCodec<? extends CustomUnbakedBlockStateModel>>> BLOCK_STATE_MODEL_TYPE =
        key("block_state_model_type");
    public static final ResourceKey<Registry<MapCodec<? extends CustomBlockModelDefinition>>> BLOCK_STATE_MODEL_DISPATCHER_TYPE =
        key("block_state_model_dispatcher_type");

    private static <T> ResourceKey<Registry<T>> key(String name) {
      return ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("neoforge", name));
    }

    private Keys() {
    }
  }

  private NeoForgeClientRegistries() {
  }
}
