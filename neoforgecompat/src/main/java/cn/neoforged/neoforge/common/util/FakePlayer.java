package cn.neoforged.neoforge.common.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * NeoForge 兼容层：假玩家标记类型。
 *
 * <p>Fabric 上没有自动构造的假玩家实现，Mantle 仅用 {@code instanceof} 做识别，
 * 因此这里提供类型占位。</p>
 */
public class FakePlayer extends ServerPlayer {
  private FakePlayer(ServerLevel level) {
    super(level.getServer(), level, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "fake_player"),
        net.minecraft.server.level.ClientInformation.createDefault());
  }
}
