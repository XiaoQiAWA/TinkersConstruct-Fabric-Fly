package cn.neoforged.neoforge.common.extensions;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import cn.neoforged.neoforge.network.IContainerFactory;

/** NeoForge 兼容层：菜单类型扩展。 */
public interface IMenuTypeExtension {
  /** 菜单打开数据以原始字节数组承载，与原版/NeoForge 的缓冲区契约一致。 */
  StreamCodec<RegistryFriendlyByteBuf, byte[]> DATA_CODEC = new StreamCodec<>() {
    @Override
    public byte[] decode(RegistryFriendlyByteBuf buffer) {
      return buffer.readByteArray();
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, byte[] data) {
      buffer.writeByteArray(data);
    }
  };

  static <T extends AbstractContainerMenu> MenuType<T> create(IContainerFactory<T> factory) {
    return new ExtendedMenuType<T, byte[]>(
      (containerId, inventory, data) -> factory.create(containerId, inventory,
        new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), inventory.player.registryAccess())),
      DATA_CODEC);
  }
}
