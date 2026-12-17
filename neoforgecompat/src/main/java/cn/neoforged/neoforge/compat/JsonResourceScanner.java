package cn.neoforged.neoforge.compat;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.util.Map;

/**
 * 兼容层：目录级 JSON 扫描。
 *
 * <p>NeoForge 在原版 {@code SimpleJsonResourceReloadListener} 上补充了
 * {@code scanDirectory}，26.4 原版已移除该入口，这里提供等价实现。</p>
 */
public final class JsonResourceScanner {
  private static final Logger LOGGER = LoggerFactory.getLogger("neoforgecompat/JsonResourceScanner");

  private JsonResourceScanner() {
  }

  /** 扫描给定前缀下的所有 JSON 文件并按编解码器解析到输出映射。 */
  public static <T> void scanDirectory(ResourceManager manager, FileToIdConverter converter,
                                       DynamicOps<JsonElement> ops, Codec<T> codec, Map<Identifier, T> output) {
    for (Map.Entry<Identifier, Resource> entry : converter.listMatchingResources(manager).entrySet()) {
      Identifier id = converter.fileToId(entry.getKey());
      try (Reader reader = entry.getValue().openAsReader()) {
        JsonElement json = JsonParser.parseReader(reader);
        codec.parse(ops, json).resultOrPartial(error -> LOGGER.error("Couldn't parse data file {}: {}", id, error))
          .ifPresent(value -> output.put(id, value));
      } catch (Exception exception) {
        LOGGER.error("Couldn't read data file {}", id, exception);
      }
    }
  }

  /** 使用 JSON 操作扫描目录。 */
  public static <T> void scanDirectory(ResourceManager manager, FileToIdConverter converter, Codec<T> codec, Map<Identifier, T> output) {
    scanDirectory(manager, converter, JsonOps.INSTANCE, codec, output);
  }
}
