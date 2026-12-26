package cn.neoforged.neoforge.compat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import cn.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

/** 兼容层：在模组注册阶段结束后广播 {@code RegisterSpawnPlacementsEvent}。 */
public final class SpawnPlacementCompat {
  private SpawnPlacementCompat() {
  }

  private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("neoforgecompat");
  private static boolean fired;

  @SuppressWarnings({"unchecked", "rawtypes"})
  public static void fire() {
    if (fired) {
      return;
    }
    fired = true;
    try {
      Field field = SpawnPlacements.class.getDeclaredField("DATA_BY_TYPE");
      field.setAccessible(true);
      Map<EntityType<?>, Object> dataByType = (Map<EntityType<?>, Object>) field.get(null);
      Map<EntityType<?>, RegisterSpawnPlacementsEvent.MergedSpawnPredicate<?>> eventMap = new HashMap<>();
      for (Map.Entry<EntityType<?>, Object> entry : dataByType.entrySet()) {
        Object data = entry.getValue();
        Heightmap.Types heightmap = (Heightmap.Types) readAccessor(data, "heightMap");
        SpawnPlacementType placement = (SpawnPlacementType) readAccessor(data, "placement");
        SpawnPlacements.SpawnPredicate<?> predicate =
            (SpawnPlacements.SpawnPredicate<?>) readAccessor(data, "predicate");
        eventMap.put(entry.getKey(),
            new RegisterSpawnPlacementsEvent.MergedSpawnPredicate(predicate, placement, heightmap));
      }

      NeoForgeRegistrationBridge.post(new RegisterSpawnPlacementsEvent((Map) eventMap));

      Class<?> dataClass = Class.forName("net.minecraft.world.entity.SpawnPlacements$Data");
      Constructor<?> constructor = dataClass.getDeclaredConstructor(
          Heightmap.Types.class, SpawnPlacementType.class, SpawnPlacements.SpawnPredicate.class);
      constructor.setAccessible(true);
      for (Map.Entry<EntityType<?>, RegisterSpawnPlacementsEvent.MergedSpawnPredicate<?>> entry : eventMap.entrySet()) {
        RegisterSpawnPlacementsEvent.MergedSpawnPredicate<?> merged = entry.getValue();
        dataByType.put(entry.getKey(),
            constructor.newInstance(merged.getHeightmapType(), merged.getSpawnType(), merged.build()));
      }
    } catch (Throwable throwable) {
      LOGGER.error("[neocompat] Failed to fire RegisterSpawnPlacementsEvent", throwable);
    }
  }

  private static Object readAccessor(Object data, String name) throws Exception {
    Method method = data.getClass().getDeclaredMethod(name);
    method.setAccessible(true);
    return method.invoke(data);
  }
}
