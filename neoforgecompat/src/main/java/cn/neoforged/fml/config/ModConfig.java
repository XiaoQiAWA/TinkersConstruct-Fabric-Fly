package cn.neoforged.fml.config;

/** NeoForge 兼容层：配置类型。 */
public final class ModConfig {
  private ModConfig() {
  }

  public enum Type {
    /** 仅服务端读取、不同步的本地配置。 */
    LOCAL,
    COMMON,
    CLIENT,
    /** 由服务端同步给客户端的配置。 */
    SYNCED,
    SERVER,
    STARTUP
  }
}
