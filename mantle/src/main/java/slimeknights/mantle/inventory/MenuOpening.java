package slimeknights.mantle.inventory;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.OptionalInt;
import java.util.function.Consumer;

/** NeoForge 兼容层：以 Fabric 的扩展菜单提供者打开容器。 */
public final class MenuOpening {
  private MenuOpening() {
  }

  /**
   * 打开一个携带额外客户端数据的菜单。
   *
   * <p>NeoForge 通过 {@code MenuProvider#writeClientSideData} 追加数据；Fabric 对应的机制是
   * {@link ExtendedMenuProvider}，数据在打开时序列化为字节数组并传给客户端的菜单工厂。</p>
   */
  public static OptionalInt open(ServerPlayer player, MenuProvider provider, BlockPos pos) {
    return open(player, provider, buffer -> buffer.writeBlockPos(pos));
  }

  /** 用给定的缓冲区写入逻辑打开菜单。 */
  public static OptionalInt open(ServerPlayer player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> writer) {
    RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
    writer.accept(buffer);
    byte[] data = new byte[buffer.readableBytes()];
    buffer.readBytes(data);
    return player.openMenu(new ExtendedMenuProvider<byte[]>() {
      @Override
      public Component getDisplayName() {
        return provider.getDisplayName();
      }

      @Override
      public AbstractContainerMenu createMenu(int id, Inventory inventory, Player opener) {
        return provider.createMenu(id, inventory, opener);
      }

      @Override
      public byte[] getScreenOpeningData(ServerPlayer opener) {
        return data;
      }
    });
  }
}
