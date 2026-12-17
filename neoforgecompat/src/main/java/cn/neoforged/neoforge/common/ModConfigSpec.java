package cn.neoforged.neoforge.common;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * NeoForge 兼容层：简化的 TOML 配置规格。
 *
 * <p>支持 Mantle 及常见模组使用的布尔、整数、浮点、字符串、枚举与列表配置项，
 * 文件格式采用扁平 TOML 键值对。</p>
 */
public final class ModConfigSpec {
  private final List<ConfigValue<?>> values = new ArrayList<>();

  private ModConfigSpec(List<ConfigValue<?>> values) {
    this.values.addAll(values);
  }

  /** 读取配置文件；不存在时写入默认值。 */
  public void load(Path file) {
    Map<String, String> entries = new LinkedHashMap<>();
    try {
      if (Files.exists(file)) {
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
          String trimmed = line.trim();
          if (trimmed.isEmpty() || trimmed.startsWith("#")) {
            continue;
          }
          int split = trimmed.indexOf('=');
          if (split < 0) {
            continue;
          }
          entries.put(trimmed.substring(0, split).trim(), trimmed.substring(split + 1).trim());
        }
      }
      for (ConfigValue<?> value : values) {
        String raw = entries.get(value.getPath());
        if (raw != null) {
          value.loadValue(raw);
        }
      }
      write(file);
    } catch (IOException | RuntimeException e) {
      // 配置读取失败不应该阻止游戏启动，保留默认值。
      System.err.println("[Mantle] Failed to load config " + file + ": " + e);
      for (ConfigValue<?> value : values) {
        value.reset();
      }
    }
  }

  private void write(Path file) throws IOException {
    if (file.getParent() != null) {
      Files.createDirectories(file.getParent());
    }
    StringBuilder builder = new StringBuilder();
    builder.append("# Mantle configuration\n");
    for (ConfigValue<?> value : values) {
      for (String comment : value.comments) {
        builder.append("# ").append(comment).append('\n');
      }
      builder.append(value.getPath()).append(" = ").append(value.serialize()).append("\n\n");
    }
    Files.writeString(file, builder.toString(), StandardCharsets.UTF_8);
  }

  /** 配置构建器。 */
  public static class Builder {
    private final List<ConfigValue<?>> values = new ArrayList<>();
    private final Deque<String> path = new ArrayDeque<>();
    private final List<String> comments = new ArrayList<>();
    private String translationKey;

    public Builder comment(String... lines) {
      comments.clear();
      for (String line : lines) {
        comments.add(line);
      }
      return this;
    }

    public Builder translation(String key) {
      this.translationKey = key;
      return this;
    }

    public Builder push(String segment) {
      path.addLast(segment);
      return this;
    }

    public Builder pop() {
      if (!path.isEmpty()) {
        path.removeLast();
      }
      return this;
    }

    public Builder pop(int count) {
      for (int i = 0; i < count && !path.isEmpty(); i++) {
        path.removeLast();
      }
      return this;
    }

    /** 兼容层：标记该配置需要重启世界才生效（不做额外处理）。 */
    public Builder worldRestart() {
      return this;
    }

    public BooleanValue define(String key, boolean defaultValue) {
      BooleanValue value = new BooleanValue(path(key), defaultValue, comments, translationKey);
      values.add(value);
      return value;
    }

    public IntValue define(String key, int defaultValue) {
      IntValue value = new IntValue(path(key), defaultValue, comments, translationKey);
      values.add(value);
      return value;
    }

    public IntValue defineInRange(String key, int defaultValue, int min, int max) {
      IntValue value = new IntValue(path(key), defaultValue, comments, translationKey) {
        @Override
        protected Integer parseValue(String raw) {
          return Math.max(min, Math.min(max, super.parseValue(raw)));
        }
      };
      values.add(value);
      return value;
    }

    public DoubleValue define(String key, double defaultValue) {
      DoubleValue value = new DoubleValue(path(key), defaultValue, comments, translationKey);
      values.add(value);
      return value;
    }

    public DoubleValue define(String key, float defaultValue) {
      return define(key, (double) defaultValue);
    }

    public DoubleValue defineInRange(String key, double defaultValue, double min, double max) {
      DoubleValue value = new DoubleValue(path(key), defaultValue, comments, translationKey) {
        @Override
        protected Double parseValue(String raw) {
          return Math.max(min, Math.min(max, super.parseValue(raw)));
        }
      };
      values.add(value);
      return value;
    }

    public DoubleValue defineInRange(String key, float defaultValue, float min, float max) {
      return defineInRange(key, (double) defaultValue, (double) min, (double) max);
    }

    public IntValue defineInRange(String key, long defaultValue, long min, long max) {
      return defineInRange(key, (int) defaultValue, (int) min, (int) max);
    }

    public ConfigValue<String> define(String key, String defaultValue) {
      ConfigValue<String> value = new ConfigValue<>(path(key), defaultValue, comments, translationKey) {
        @Override
        protected String parseValue(String raw) {
          return unquote(raw);
        }

        @Override
        protected String serialize() {
          return '"' + get().replace("\\", "\\\\").replace("\"", "\\\"") + '"';
        }
      };
      values.add(value);
      return value;
    }

    public <E extends Enum<E>> EnumValue<E> defineEnum(String key, E defaultValue) {
      EnumValue<E> value = new EnumValue<>(path(key), defaultValue, comments, translationKey);
      values.add(value);
      return value;
    }

    public <T> ConfigValue<List<? extends T>> defineList(String key, List<? extends T> defaultValue, Predicate<Object> validator) {
      ConfigValue<List<? extends T>> value = new ListValue<>(path(key), defaultValue, comments, translationKey);
      values.add(value);
      return value;
    }

    public ConfigValue<List<? extends String>> defineListAllowEmpty(List<String> key, Supplier<List<? extends String>> defaultValue,
                                                                   Predicate<Object> validator) {
      return defineList(String.join(".", key), defaultValue.get(), validator);
    }

    public ModConfigSpec build() {
      return new ModConfigSpec(values);
    }

    /** 把构建器交给配置类构造，返回配置对象与构建出的规范。 */
    public <T> org.apache.commons.lang3.tuple.Pair<T, ModConfigSpec> configure(java.util.function.Function<Builder, T> factory) {
      return org.apache.commons.lang3.tuple.Pair.of(factory.apply(this), build());
    }

    private String path(String key) {
      if (path.isEmpty()) {
        return key;
      }
      return String.join(".", path) + "." + key;
    }
  }

  /** 单个配置值。 */
  public static class ConfigValue<T> {
    private final String path;
    private final T defaultValue;
    private final List<String> comments;
    private final String translationKey;
    private T value;

    ConfigValue(String path, T defaultValue, List<String> comments, String translationKey) {
      this.path = path;
      this.defaultValue = defaultValue;
      this.comments = List.copyOf(comments);
      this.translationKey = translationKey;
      this.value = defaultValue;
    }

    public T get() {
      return value;
    }

    /** NeoForge 风格：布尔值取值。 */
    public boolean getAsBoolean() {
      return Boolean.TRUE.equals(value);
    }

    /** NeoForge 风格：整型取值。 */
    public int getAsInt() {
      return value instanceof Number number ? number.intValue() : 0;
    }

    /** NeoForge 风格：浮点取值。 */
    public double getAsDouble() {
      return value instanceof Number number ? number.doubleValue() : 0;
    }

    /** NeoForge 风格：字符串取值。 */
    public String getAsString() {
      return String.valueOf(value);
    }

    public void set(T value) {
      this.value = value;
    }

    public String getPath() {
      return path;
    }

    public String getTranslationKey() {
      return translationKey;
    }

    void loadValue(String raw) {
      value = parseValue(raw);
    }

    @SuppressWarnings("unchecked")
    protected T parseValue(String raw) {
      if (defaultValue instanceof String) {
        return (T) unquote(raw);
      }
      return (T) raw;
    }

    protected String serialize() {
      return String.valueOf(value);
    }

    void reset() {
      value = defaultValue;
    }
  }

  public static class BooleanValue extends ConfigValue<Boolean> {
    BooleanValue(String path, Boolean defaultValue, List<String> comments, String translationKey) {
      super(path, defaultValue, comments, translationKey);
    }

    @Override
    protected Boolean parseValue(String raw) {
      return Boolean.parseBoolean(raw);
    }
  }

  public static class IntValue extends ConfigValue<Integer> {
    IntValue(String path, Integer defaultValue, List<String> comments, String translationKey) {
      super(path, defaultValue, comments, translationKey);
    }

    @Override
    protected Integer parseValue(String raw) {
      return Integer.parseInt(raw.trim());
    }
  }

  public static class DoubleValue extends ConfigValue<Double> {
    DoubleValue(String path, Double defaultValue, List<String> comments, String translationKey) {
      super(path, defaultValue, comments, translationKey);
    }

    @Override
    protected Double parseValue(String raw) {
      return Double.parseDouble(raw.trim());
    }
  }

  public static class EnumValue<E extends Enum<E>> extends ConfigValue<E> {
    EnumValue(String path, E defaultValue, List<String> comments, String translationKey) {
      super(path, defaultValue, comments, translationKey);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected E parseValue(String raw) {
      String name = unquote(raw).trim();
      Class<E> type = (Class<E>) get().getDeclaringClass();
      try {
        return Enum.valueOf(type, name.toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException e) {
        return Enum.valueOf(type, name);
      }
    }

    @Override
    protected String serialize() {
      return '"' + get().name() + '"';
    }
  }

  private static class ListValue<T> extends ConfigValue<List<? extends T>> {
    ListValue(String path, List<? extends T> defaultValue, List<String> comments, String translationKey) {
      super(path, defaultValue, comments, translationKey);
    }

    @Override
    protected List<? extends T> parseValue(String raw) {
      String content = raw.trim();
      if (content.startsWith("[")) {
        content = content.substring(1);
      }
      if (content.endsWith("]")) {
        content = content.substring(0, content.length() - 1);
      }
      List<T> result = new ArrayList<>();
      if (content.isBlank()) {
        return result;
      }
      for (String part : content.split(",")) {
        String item = part.trim();
        if (!item.isEmpty()) {
          @SuppressWarnings("unchecked")
          T converted = (T) unquote(item);
          result.add(converted);
        }
      }
      return result;
    }

    @Override
    protected String serialize() {
      StringBuilder builder = new StringBuilder("[");
      List<? extends T> list = get();
      for (int i = 0; i < list.size(); i++) {
        if (i > 0) {
          builder.append(", ");
        }
        builder.append('"').append(String.valueOf(list.get(i)).replace("\\", "\\\\").replace("\"", "\\\"")).append('"');
      }
      return builder.append(']').toString();
    }
  }

  private static String unquote(String raw) {
    String value = raw.trim();
    if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'")))) {
      value = value.substring(1, value.length() - 1);
      value = value.replace("\\\"", "\"").replace("\\\\", "\\");
    }
    return value;
  }
}
