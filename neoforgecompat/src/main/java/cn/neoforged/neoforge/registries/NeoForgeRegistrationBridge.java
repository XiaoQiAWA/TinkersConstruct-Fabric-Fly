package cn.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import cn.neoforged.bus.api.IEventBus;
import cn.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import cn.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import cn.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import cn.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import cn.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import cn.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 兼容层：NeoForge 的延迟注册与启动时序桥接。
 *
 * <p>Fabric 把原版注册表的构建拆成了两步：启动早期只填充原版内容，模组初始化完成后才冻结。
 * 兼容层相应地分两阶段广播：</p>
 * <ol>
 *   <li>{@code createContents} 结束时（模组尚未初始化）执行预启动阶段登记的注册器初始化，
 *       让延迟注册器的条目进入原版注册表；</li>
 *   <li>注册表冻结前（模组已经初始化完成）广播 {@code RegisterEvent} 及模组生命周期事件。</li>
 * </ol>
 */
public final class NeoForgeRegistrationBridge {
  private static final Logger LOGGER = LogManager.getLogger("NeoForgeCompat/Registration");
  private static final List<Runnable> BOOTSTRAPS = new CopyOnWriteArrayList<>();
  /** 不存在于原版注册表根中的 NeoForge 自定义注册表 */
  private static final List<ResourceKey<? extends Registry<?>>> CUSTOM_KEYS = List.of(
    NeoForgeRegistries.Keys.CONDITION_CODECS,
    NeoForgeRegistries.Keys.BIOME_MODIFIERS,
    NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
    NeoForgeRegistries.Keys.INGREDIENT_TYPES,
    NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES,
    NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS
  );

  private static volatile IEventBus modBus;
  private static volatile boolean modInitialized;
  /** 实体属性修改事件是否已经广播 */
  private static volatile boolean entityAttributesPosted;
  private static volatile boolean bootstrapped;
  private static volatile boolean bootstrapComplete;
  private static volatile boolean modEventsPosted;
  /** 客户端初始化回调，由客户端入口点登记 */
  private static volatile Runnable clientSetupHook;
  /** 已经广播过 {@code RegisterEvent} 的注册表根 */
  private static final java.util.Set<Registry<?>> POSTED_ROOTS =
    java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

  private NeoForgeRegistrationBridge() {
  }

  /**
   * 登记在注册表冻结前执行的回调，依赖模组应在此触发自身注册器类的类初始化。
   *
   * <p>回调里可以安全引用已注册的原版对象（例如 {@code SoundEvents}）。</p>
   */
  public static void addBootstrap(Runnable bootstrap) {
    BOOTSTRAPS.add(bootstrap);
  }

  /** 设置模组事件总线，用于广播 {@code RegisterEvent}。 */
  public static void setModBus(IEventBus bus) {
    modBus = bus;
  }

  public static IEventBus getModBus() {
    return modBus;
  }

  /** 获取（必要时创建）模组事件总线。 */
  public static IEventBus getOrCreateModBus() {
    IEventBus bus = modBus;
    if (bus == null) {
      synchronized (NeoForgeRegistrationBridge.class) {
        if (modBus == null) {
          modBus = new cn.neoforged.bus.api.EventBus();
        }
        bus = modBus;
      }
    }
    return bus;
  }

  /** 模组入口点全部执行完毕时调用，之后注册表冻结前会广播注册事件。 */
  public static void setModInitialized() {
    modInitialized = true;
  }

  /**
   * 确保 {@code EntityAttributeModificationEvent} 只广播一次。
   *
   * <p>启动顺序异常时模组事件块可能被跳过，而属性表一旦被查询就无法再追加，
   * 因此在首次查询默认属性时兜底广播一次。</p>
   */
  public static void ensureEntityAttributesPosted() {
    if (entityAttributesPosted) {
      return;
    }
    entityAttributesPosted = true;
    LOGGER.info("[neocompat] posting EntityAttributeModificationEvent (modInitialized={})", modInitialized);
    post(new EntityAttributeModificationEvent());
    EntityAttributeModificationEvent.freeze();
    LOGGER.info("[neocompat] entity attribute extras registered for {} entity types", EntityAttributeModificationEvent.extraTypeCount());
  }

  /**
   * 广播 {@code EntityAttributeCreationEvent}，把模组实体的属性表登记到 Fabric 的默认属性注册表。
   *
   * <p>NeoForge 会把该事件收集到的属性表直接写进 {@code DefaultAttributes}；
   * Fabric 需要显式调用 {@code FabricDefaultAttributeRegistry#register}，
   * 否则模组实体的属性提供器为 {@code null}，实例化时读取生命值就会空指针。</p>
   */
  public static void postEntityAttributes() {
    Map<EntityType<? extends LivingEntity>, AttributeSupplier> attributes = new HashMap<>();
    post(new EntityAttributeCreationEvent(attributes));
    for (Map.Entry<EntityType<? extends LivingEntity>, AttributeSupplier> entry : attributes.entrySet()) {
      FabricDefaultAttributeRegistry.register(entry.getKey(), entry.getValue());
    }
    LOGGER.info("[neocompat] registered default attributes for {} entity types", attributes.size());
  }

  public static boolean isModInitialized() {
    return modInitialized;
  }

  /** 注册表填充完成、尚未冻结时调用：执行依赖模组的注册器初始化并写入内容。 */
  public static void flushBeforeFreeze(Registry<? extends Registry<?>> root) {
    if (!bootstrapped) {
      bootstrapped = true;
      for (Runnable bootstrap : BOOTSTRAPS) {
        try {
          bootstrap.run();
        } catch (Throwable throwable) {
          LOGGER.error("Failed to run NeoForge compat bootstrap", throwable);
        }
      }
    }
    DeferredRegister.flushAll(root);
  }

  /**
   * 模组初始化完成后、注册表冻结前调用：广播 NeoForge 的注册事件与模组生命周期事件。
   *
   * @param root 即将冻结的注册表根
   */
  public static void flushAfterModInit(Registry<? extends Registry<?>> root) {
    if (!modInitialized) {
      return;
    }
    getOrCreateModBus();
    if (!modEventsPosted) {
      modEventsPosted = true;
      post(new BlockEntityTypeAddBlocksEvent());
      // 先写入延迟注册器，注册事件监听器才能看到目前注册表里的全部内容
      DeferredRegister.flushAll(root);
      flushRemainder();
      postRegisterEvents(root);
      for (ResourceKey<? extends Registry<?>> key : CUSTOM_KEYS) {
        post(new RegisterEvent(key));
      }
      // 所有实体类型注册完成后再广播生成放置事件
      cn.neoforged.neoforge.compat.SpawnPlacementCompat.fire();
      // 物品注册完成后广播默认组件修改事件
      cn.neoforged.neoforge.internal.DataComponentModifiers.init();
      // 炼药锅内容必须先于能力事件初始化（包含原版水/熔岩锅与模组注册的粉末雪锅）
      cn.neoforged.neoforge.fluids.CauldronFluidContent.init();
      post(new RegisterCapabilitiesEvent());
      // 模组注册完成后再补充原版与兜底能力提供者（桶、容器、炼药锅、玩家物品栏等）
      cn.neoforged.neoforge.capabilities.CapabilityHooks.registerVanillaProviders(new RegisterCapabilitiesEvent());
      cn.neoforged.neoforge.capabilities.CapabilityHooks.registerFallbackVanillaProviders(new RegisterCapabilitiesEvent());
      cn.neoforged.neoforge.capabilities.CapabilityHooks.registerCauldronProviders(new RegisterCapabilitiesEvent());
      postEntityAttributes();
      ensureEntityAttributesPosted();
      post(new RegisterPayloadHandlersEvent());
      NewDatapackRegistryEvent datapackRegistries = new NewDatapackRegistryEvent();
      post(datapackRegistries);
      try {
        datapackRegistries.process();
      } catch (Throwable throwable) {
        LOGGER.error("Failed to process datapack registry event", throwable);
      }
      post(new FMLCommonSetupEvent());
      Runnable clientSetup = clientSetupHook;
      if (clientSetup != null) {
        clientSetup.run();
      }
    } else {
      DeferredRegister.flushAll(root);
      postRegisterEvents(root);
    }
  }

  /** 客户端模组在入口点登记初始化回调，等所有模组加载完成、注册表冻结前执行。 */
  public static void addClientSetupHook(Runnable hook) {
    clientSetupHook = hook;
  }

  /** 对给定注册表根中的每个注册表广播 {@code RegisterEvent}，同一个根只广播一次。 */
  @SuppressWarnings({"unchecked", "rawtypes"})
  public static void postRegisterEvents(Registry<? extends Registry<?>> root) {
    if (root == null || !POSTED_ROOTS.add(root)) {
      return;
    }
    Registry rawRoot = (Registry) root;
    for (Object element : (java.util.Set<?>) rawRoot.registryKeySet()) {
      ResourceKey key = (ResourceKey) element;
      Registry child = (Registry) rawRoot.getValue(key);
      if (child == null) {
        continue;
      }
      post(new RegisterEvent(key, child));
    }
  }

  /** 原版启动完成后调用：处理剩余的自定义注册表内容。 */
  public static void flushRemainder() {
    if (bootstrapComplete) {
      return;
    }
    bootstrapComplete = true;
    DeferredRegister.flushAll(null);
  }

  /**
   * 向模组总线与游戏总线分发事件。
   *
   * <p>NeoForge 的 {@code @EventBusSubscriber} 会区分两条总线，而模组代码经常混用；
   * 兼容层把事件同时投递到两条总线，保证任意注册方式都能收到。</p>
   */
  public static void post(cn.neoforged.bus.api.Event event) {
    IEventBus modBus = getOrCreateModBus();
    postSafely(modBus, event);
    cn.neoforged.bus.api.IEventBus gameBus = cn.neoforged.neoforge.common.NeoForge.EVENT_BUS;
    if (gameBus != modBus) {
      postSafely(gameBus, event);
    }
  }

  private static void postSafely(IEventBus bus, cn.neoforged.bus.api.Event event) {
    try {
      bus.post(event);
    } catch (Throwable throwable) {
      LOGGER.error("Failed to post {}", event.getClass().getName(), throwable);
    }
  }
}
