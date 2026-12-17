package cn.neoforged.fml;

/** NeoForge 兼容层：逻辑侧枚举。 */
public enum LogicalSide {
  CLIENT,
  SERVER;

  public boolean isClient() {
    return this == CLIENT;
  }

  public boolean isServer() {
    return this == SERVER;
  }

  public static LogicalSide of(boolean isClient) {
    return isClient ? CLIENT : SERVER;
  }
}
