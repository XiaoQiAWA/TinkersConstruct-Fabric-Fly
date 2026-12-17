# 移植Mantle至Fabric平台

> **Workspace:** d:\Mantle-Unofficial-26.1-Port-26.4

---

**User**

此Mantle分支是26.4-Neoforge版，请将它移植到Fabric，我的世界源码：D:\Saved  MC SRC;示例26.4Fabric仓库:"D:\template-mod-template-26.4"FabricAPI源码D:\fabric-api-26.4

**Assistant**

我先了解一下当前项目的结构和内容。

我先验证 Fabric 工具链能否离线工作（用模板仓库试编译），同时梳理移植范围。

工具链可用（Loom 1.19.7 + MC 26.4 + Fabric API 0.169.3）。现在评估 NeoForge 补丁 API 的耦合深度。

---

**User**

我给的26.4反编译源码在"D:\Saved MC SRC\mc26.4src.zip"是一个压缩包，java源代码

**Assistant**

收到，我会直接使用那个反编译源码包作为 API 参考。先检查依赖缓存情况，再搭建 Fabric 构建骨架。

现在开始搭建 Fabric 构建骨架。

已获得编译基线：1,697 个错误。我来分类统计，制定系统性移植计划。

先加入注解依赖，再逐类分析关键的 NeoForge API 用法，确保兼容层签名正确。

---

**User**

本机Git/gh可用，可从Github上cloneNeoforge源码或其他源码

**Assistant**

网络与 GitHub 可用。我克隆 NeoForge 26.4 源码作 API 参考，同时搜索是否已有 Mantle 的 Fabric 移植可借用。

---

**User**

/background_command_completed

**Assistant**

参考仓库采用了 Porting Lib（在 Fabric 上模拟 NeoForge API）。我看看它的适配方式，这决定我们最高效的移植路线。

Porting Lib 不支持 26.4，参考移植也不完整。我改为基于已克隆的 NeoForge 源码实现兼容层。先看清 Mantle 流体层的实现依赖。

---

**User**

注意到官方文档写明支持NeoForge 26.4.0.4-beta，实测更高版本的Neoforge无法加载它，请clone这个版本参考

**Assistant**

现在明确了关键机制：Loom 支持 `loom:injected_interfaces`（编译期接口注入），可让 Mantle 对原版类的 NeoForge 扩展方法调用保持不变。我开始实施兼容层。

现在开始写兼容层第一批（FML 注解、事件总线、环境、Dist）。

接下来实现注册系统兼容层（DeferredRegister/DeferredHolder/RegisterEvent/自定义注册表）。

实现条件系统兼容层（ICondition/ConditionalOps/WithConditions/条件注册表）。

实现流体栈与基础流体兼容层。

服务端/通用兼容层已基本通过编译，剩余错误集中在客户端渲染与 JEI 层。我整理交接状态后继续。

继续实现客户端兼容层。先确认当前编译状态。

现在写 living 实体相关的事件类：

现在处理剩余的事件和常用类：

现在处理 ModelData 和 ModelProperty：

接下来处理液体着色源，接近逐字复制：

接下来处理 JEI NeoForge 类型：把它们改用 Fabric 的等价类型：

当前编译错误已从 143 增加到 419 处（之前被 javac 的早期阶段截断而未显示）。分析后发现剩余问题集中在“NeoForge 改造过的原版客户端 API”上，而不是缺少简单的兼容类：

| 缺失的 NeoForge 原版补丁 | 出现次数 | 涉及的 Mantle 部分 |
|---|---|---|
| `FluidModel.fluidTintSource()` | 16 | 液体渲染、物品模型 |
| `BookScreen.setParent(...)`、`FontManager.fontSets`、`Font.Provider` | ~26 | 书 UI |
| `CuboidFace.faceData()` / `CuboidModelElement(7 参)` | 12 | 自定义方块模型 |
| `Identifier.create(...)`、`getModelData(BlockPos)` | 20 | 模型/方块实体 |
| `TagsProvider`/`TagAppender`（26.4 数据生成 API 差异） | ~36 | 数据生成 |
| JEI `NeoForgeTypes`、`registerFluidSubtypes` | 6 | JEI 插件 |

这些都需要逐处改写为原版 26.4 的等价写法（会丢失逐面颜色/发光、字体等 NeoForge 专有渲染特性）。工作量集中在客户端视觉层，而核心逻辑层（流体、传输、配方、注册、网络）已经基本可用。

请确认接下来的取舍：

明白。按“完整移植、保留特性”推进。我先把 419 处错误整理成结构化清单，再分批处理。

现在给配置值补上 NeoForge 风格的取值方法：

进度小结（本轮）：

**编译错误 419 → 175**，本轮完成的工作：

1. **建立快速诊断回路**：新增 [run-javac.ps1](file:///d:/Mantle-Unofficial-26.1-Port-26.4/run-javac.ps1)、[summarize-errors.ps1](file:///d:/Mantle-Unofficial-26.1-Port-26.4/summarize-errors.ps1)，绕开 Gradle 折行与控制台宽度问题，直接调用 JDK 25 的 javac 拿到完整未截断诊断（Mixin 类临时排除，交给 Gradle 校验）。

2. **补齐客户端兼容层**（`net.neoforged.neoforge.client.*`）：`RecipesReceivedEvent`、`ClientPlayerNetworkEvent`、`RenderGuiLayerEvent`、`AddClientReloadListenersEvent`、`RegisterFluidModelsEvent`、`RegisterRenderPipelinesEvent`、`RegisterClientCommandsEvent`、`IClientItemExtensions`、`IClientFluidExtensions`、`RegisterClientExtensionsEvent`、`FluidTintSource/FluidTintSources`、`VanillaGuiLayers`、`NeoForgeClientRegistries`、`CustomUnbakedBlockStateModel`、`ExtraFaceData`、`ComposedModelState`、`UnbakedElementsHelper`、`ClientHooks`、`PictureInPictureRendererRegistration`。

3. **补齐通用事件与类型**：`OnDatapackSyncEvent`、`RegisterCommandsEvent`、`TagsUpdatedEvent`、`SortedReloadListenerEvent`、`AddServerReloadListenersEvent`、`BuildCreativeModeTabContentsEvent`（基于 Fabric `CreativeModeTabEvents`）、`LivingDeath/Drops/ExperienceDrop/KnockBackEvent`、`EntityLeaveLevelEvent`、`EntityAttributeModificationEvent`、`BlockDropsEvent`、`EnchantedEntityLootEvent`、`PlayerInteractEvent`、`ModelData/ModelProperty`、`SizedIngredient`、`NeoForgeMod`、`BooleanAttribute/PercentageAttribute`、`FakePlayer`、`RegisterCauldronFluidContentEvent`、`DeferredRegister.DataComponents`。

4. **JEI 桥接**：Fabric 版 JEI 没有 `NeoForgeTypes`，新增 [NeoForgeTypes.java](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/mezz/jei/api/neoforge/NeoForgeTypes.java) 与配套的 [FluidStackIngredientHelper](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/plugin/jei/fluid/FluidStackIngredientHelper.java)、[FluidStackIngredientRenderer](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/plugin/jei/fluid/FluidStackIngredientRenderer.java)，在 `registerIngredients` 中注册自定义 `FluidStack` 配料类型。

5. **数据生成 API 迁移**：重写 [BlockTagProviderExtension](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/data/BlockTagProviderExtension.java)、[ItemTagProviderExtension](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/data/ItemTagProviderExtension.java)（26.4 的 `TagAppender`/`TagEntry.Lookup` 语义），并把 `ItemTags.create` 等改为 `TagKey.create`。

6. **访问加宽**：[mantle.accesswidener](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/resources/mantle.accesswidener) 增加 `FaceBakery.defaultFaceUV`、`TagBuilder.entries`、`ShapedRecipeBuilder`/`ShapedRecipe`/`DataSlot`/`FontManager`/`SpriteContents`/`LootTable`/`StructureTemplate` 等条目。

剩余 175 处，集中在：模型层逐面数据（需要旁表 + Mixin 才能真正保留颜色/发光）、书 UI 字体与坐标、配方构建器 `RecipeOutput.accept(ResourceKey,…)` 新签名、方块实体与容器 API 微调。下一步按“模型层 → 书 UI → 配方/杂项”顺序继续，随后再做注册时序注入（`BuiltinRegistryBuilder` + preLaunch）与三个入口点。要我继续推进就说一声。

---

**User**

继续，希望把你实现的NeoforgeAPI在FabricAPI上的兼容层独立成一个模组，以实现一个Neoforge模组改改配置就能跑在Fabric上，对于本项目，为之后移植匠魂本体做铺垫，以jar-in-jar的方式嵌套进地幔

**Assistant**

接下来写桥接、preLaunch 和 mixin 类：

本轮完成了**兼容层独立成模组**这一架构改造，并验证了构建链路：

### 构建结构（多项目 + jar-in-jar）

```
settings.gradle          -> include 'neoforgecompat'
build.gradle (Mantle)    -> implementation project(':neoforgecompat') + include project(':neoforgecompat')
neoforgecompat/          -> 独立 Fabric 模组（149 个源文件，全部 net.neoforged.*）
```

- 兼容层源码整体迁移到 [neoforgecompat/src/main/java](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/java)，包名保持不变，所以 Mantle 与后续匠魂源码**无需改 import**。
- 兼容层拥有独立的 [fabric.mod.json](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/resources/fabric.mod.json)、[accesswidener](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/resources/neoforgecompat.accesswidener) 和 [mixins](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/resources/neoforgecompat.mixins.json)。
- `:neoforgecompat:compileJava` 在 Loom 下**编译成功**（含 Mixin 注解处理器校验），说明独立模组形态可用。
- Mantle 的 fabric.mod.json 已声明 `depends: neoforgecompat`，并通过 `neoforgecompat:prelaunch` 入口点接入。

### 关键机制：注册时序（NeoForge `RegisterEvent` 等价物）

新增 [BuiltinRegistryBuilderMixin](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/java/net/neoforged/neoforge/compat/mixin/BuiltinRegistryBuilderMixin.java)：在原版 `createContents()` 结束、注册表尚未冻结的瞬间执行依赖模组回调并写入所有 `DeferredRegister`，与 NeoForge 的注册时机一致。配套 API：

- [CompatPreLaunchHook](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/java/net/neoforged/neoforge/compat/CompatPreLaunchHook.java) / [NeoForgeRegistrationBridge](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/java/net/neoforged/neoforge/registries/NeoForgeRegistrationBridge.java)：模组只登记回调，回调在原版内容填充后执行（因此可安全引用 `SoundEvents` 等）。
- Mantle 侧新增 [MantlePreLaunch](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/MantlePreLaunch.java)，声明式加载自身全部注册器类。

### 特性保留：逐面颜色/发光、位置相关模型

- [ContextualBlockStateModel](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/java/net/neoforged/neoforge/client/model/ContextualBlockStateModel.java)：镜像 NeoForge 的带位置模型接口，Mantle 的 `Native*` 模型类保持原有 `@Override` 不变即可。
- [FaceDataStore](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/java/net/neoforged/neoforge/client/model/FaceDataStore.java)：用身份旁表承载 `CuboidFace`/`CuboidModelElement` 的逐面颜色与发光（原版记录无法扩展）。
- [ModelDataAccess](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/java/net/neoforged/neoforge/client/model/ModelDataAccess.java) 映射到 Fabric 的 `getBlockEntityRenderData`；`FluidModelCompat`/`FluidCompat` 补齐 `fluidTintSource`、`getLightEmission` 语义。
- 下一步补 `ModelBlockRendererMixin`：在 `tesselateBlock` 中改调带上下文的 `collectParts`，并在 `putQuadWithTint` 里用 `QuadInstance.setColor` 应用逐面颜色，从而真正还原渲染效果。

### 当前状态

- `neoforgecompat`：**0 错误**
- `Mantle`：**143 错误**（本轮由 170 降到 143，模型层结构性错误已清除），分布集中在书 UI、配方构建器新 `RecipeOutput.accept` 签名、命令/标签处理、以及若干 NeoForge 扩展方法。

要我继续把这些剩余 143 处逐个清掉，并接上 Fabric 事件桥接（让 `NeoForge.EVENT_BUS`、`@Mod`、`@EventBusSubscriber` 自动生效，从而“NeoForge 模组改改配置就能跑”）吗？

---

**User**

继续

**Assistant**

本轮的进展与状态：

### 编译进展

| 目标 | 开始 | 现在 |
|---|---|---|
| `neoforgecompat`（独立兼容层模组） | 1 | **0** |
| `Mantle` | 143 | **87** |

### 本轮修复的类别

1. **液体渲染语义**：`FluidModel.fluidTintSource()` → 新增 `FluidModelCompat.tintSource()`；`Fluid.getLightEmission()` → 新增 `FluidCompat.lightEmission()`（用液体原版方块状态的发光等级推导）。同步修正 [FluidRenderer](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/client/render/FluidRenderer.java) 与 [FluidContainerModel](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/client/model/FluidContainerModel.java)。

2. **注册与属性**：`DeferredHolder.value()`、`asRegistryHolder()` 补齐；`MantleAttributes` 改用注册表元素类型的 `Holder<Attribute>`；`FluidDeferredRegister` 传 `asHolder()`。

3. **界面/物品 API**：
   - `Slot.getSlotIndex()` → `slot.index`，移除原版不存在的 `setBackground` 覆盖。
   - `TooltipContext.level()` → `SafeClientAccess.getLevel()`。
   - `ItemStack.getAttributeModifiers()` → `forEachModifier(MAINHAND, …)`；`getSweepHitBox` → 原版扫击包围盒。
   - `TemplateLevel.dragonParts()` 改为原版返回类型。
   - `ItemStackTemplate(Item, …)` → `builtInRegistryHolder()`。

4. **菜单打开机制**：新增 [MenuOpening](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/inventory/MenuOpening.java)，用 Fabric 的 `ExtendedMenuProvider<BlockPos>` 取代 NeoForge 的 `writeClientSideData`；[BaseContainerMenu](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/inventory/BaseContainerMenu.java) 与 [InventoryBlock](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/block/InventoryBlock.java) 同步调整。

5. **物品层模型生成**：[MantleItemLayerGenerator](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/client/model/util/MantleItemLayerGenerator.java) 改用原版 `FaceBakery.bakeQuad(ModelBaker, …, lightEmission)` 与 5 参 `MaterialInfo.of`。

6. **兼容层新增**：
   - `BlockEntityTypeAddBlocksEvent` + [BlockEntityTypeMixin](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/java/net/neoforged/neoforge/compat/mixin/BlockEntityTypeMixin.java)（让追加方块在 `isValid` 中生效）。
   - [ModelBlockRendererMixin](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/java/net/neoforged/neoforge/compat/mixin/client/ModelBlockRendererMixin.java)（区块构建时把位置上下文传给 `ContextualBlockStateModel`，这是保留“按位置换纹理”模型的关键）。
   - `ModelTransforms`、`FaceDataStore`、`ModelDataAccess`、`FluidModelCompat`、`FluidCompat`。
   - `ModConfig.Type.LOCAL/SYNCED`。

7. **构建**：`neoforgecompat` 作为独立 Loom 子项目编译通过（含 Mixin AP 校验），根项目通过 `implementation project(':neoforgecompat')` + `include` 以 jar-in-jar 嵌入。

### 剩余 87 处的主要分布

- 标签命令的 `TagEntry`/`TagFile` 新 API（`ModifyTagCommand` 8、`DumpTagCommand` 4）
- 配方构建器的 `RecipeOutput.accept(ResourceKey, Recipe, AdvancementHolder)` 新签名与 `withConditions`（`Shaped*RecipeBuilder`、`MockRecipeOutput`、`ConsumerWrapperBuilder`）
- `RecipeManager.recipeMap()`（4 个文件，需改用 `getRecipes()`）
- `LootTableInjector`（`NewDatapackRegistryEvent`/`getPool`）
- 书界面字体构建（`FontManager.fontSets`）、`Hud.leftHeight`、`TextureColorHelper.getPixelARGB`
- `FluidContainerModel` 的 `ItemModelGenerator.ItemLayerKey` 与 `CuboidItemModelWrapper` 私有构造器
- 若干 `@Override` 残留与 `MantleFlowingFluid`/`ClientTextureFluidType` 的 NeoForge 扩展方法

要我继续清理这 87 处吗？下一步我会先做“标签命令 + 配方输出签名”这两组（约 20 处），再做书界面与剩余零散项。

---

**User**

先补全用到的NeoforgeAPI实现

**Assistant**

Restore API 调用点。先做 FluidRenderer / FluidContainerModel。

补全运行期接口实现（Loom 的注入仅为编译期，运行时必须由 Mixin 声明 `implements`）。

### Relevant Code Snippets
1. d:\Mantle-Unofficial-26.1-Port-26.4\neoforgecompat\src\main\java\net\neoforged\neoforge\fluids\crafting\FluidIngredient.java:L19-L73
   — `net.neoforged.neoforge.fluids.crafting` 包中的 `FluidIngredient` 抽象类；包含 `display()` 默认实现返回 `SlotDisplay.Composite(List.of())`，以及 `of(...)` 工厂方法。未在该目录找到 `FluidStackContentsFactory` 文件。

2. d:\Mantle-Unofficial-26.1-Port-26.4\neoforgecompat\src\main\java\net\neoforged\neoforge\fluids\crafting\SimpleFluidIngredient.java:L21-L78
   — `FluidIngredient` 的简单实现，覆盖 `test(...)`、`generateFluids()`、`isSimple()`、`getType()`、`display()`；`display()` 同样返回空的 `SlotDisplay.Composite`。

3. d:\Mantle-Unofficial-26.1-Port-26.4\neoforgecompat\src\main\java\net\neoforged\neoforge\client\model\ContextualBlockStateModel.java:L19-L41
   — NeoForge 客户端扩展接口，继承 `BlockStateModel`，声明带位置上下文的 `collectParts(level, pos, state, random, output)`；默认 `collectParts(RandomSource, List)` 为空实现。

4. d:\Mantle-Unofficial-26.1-Port-26.4\neoforgecompat\src\main\java\net\neoforged\neoforge\compat\mixin\client\ModelBlockRendererMixin.java:L23-L40
   — NeoForge 对原版 `ModelBlockRenderer.tesselateBlock` 的 mixin 重写：当 `BlockStateModel` 实现 `ContextualBlockStateModel` 时调用带 `level/pos/state` 的 `collectParts`，否则调用原版单参数 `collectParts`。

5. d:\Mantle-Unofficial-26.1-Port-26.4\neoforgecompat\src\main\java\net\neoforged\neoforge\capabilities\EntityCapability.java:L9-L38
   — `EntityCapability<T,C>` 的声明与实现：维护 `EntityType -> EntityCapabilityProvider` 映射，`getCapability(Entity, C)` 根据实体类型查找 provider，缺失时返回 `null`。

6. d:\Mantle-Unofficial-26.1-Port-26.4\neoforgecompat\src\main\java\net\neoforged\neoforge\capabilities\EntityCapabilityProvider.java:L5-L10
   — `EntityCapabilityProvider<T,C>` 函数式接口，声明 `getCapability(Entity entity, C context)`，是 `EntityCapability#getCapability` 的提供者契约。

7. d:\Mantle-Unofficial-26.1-Port-26.4\src\main\java\slimeknights\mantle\client\model\NativeRetexturedBlockStateModel.java:L87-L122
   — `NativeRetexturedBlockStateModel.Baked` 实现 `ContextualBlockStateModel`，提供两个 `collectParts`：默认版本添加 fallback；带上下文版本根据 `level.getModelData(pos)` 和 retextured slot 状态选择模型面片。

8. d:\Mantle-Unofficial-26.1-Port-26.4\src\main\java\slimeknights\mantle\client\model\TextureColorHelper.java:L45-L80
   — `TextureColorHelper.computeAverageColor(TextureAtlasSprite)` 使用 `sprite.getPixelARGB(0, x, y)` 遍历 sprite 像素并计算平均颜色，是查询中 `TextureAtlasSprite#getPixelARGB` 相关实现。

---

**User**

D:\Mantle-Unofficial-26.1-Port-26.4>gradlew :neoforgecompat:build
WARNING: A restricted method in java.lang.System has been called
WARNING: java.lang.System::load has been called by net.rubygrapefruit.platform.internal.NativeLibraryLoader in an unnamed module (file:/C:/Users/qi997/.gradle/wrapper/dists/gradle-9.8.2-bin/8wepis63pzuhrlfaiy04bagwu/gradle-9.8.2/lib/native-platform-0.22-milestone-29.jar)
WARNING: Use --enable-native-access=ALL-UNNAMED to avoid a warning for callers in this module
WARNING: Restricted methods will be blocked in a future release unless native access is enabled

To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to `https://docs.gradle.org/9.8.2/userguide/gradle_daemon.html#sec:disabling_the_daemon` in the Gradle documentation.
Daemon will be stopped at the end of the build
Reusing configuration cache.
> Task :neoforgecompat:processResources FAILED

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':neoforgecompat:processResources' (registered by plugin class 'org.gradle.api.plugins.JavaBasePlugin').
> Could not copy file 'D:\Mantle-Unofficial-26.1-Port-26.4\neoforgecompat\src\main\resources\fabric.mod.json' to 'D:\Mantle-Unofficial-26.1-Port-26.4\neoforgecompat\build\resources\main\fabric.mod.json'.
   > Missing property (TooltipContext) for Groovy template expansion. Defined keys [version, minecraft_version, loader_version, fabric_api_version, jei_range].

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at `https://help.gradle.org.`

BUILD FAILED in 29s
5 actionable tasks: 3 executed, 2 up-to-date
Configuration cache entry reused.

**Assistant**

已将 Mantle 用到的 NeoForge API 在 `neoforgecompat` 里补齐，并完成构建验证。

## 本次补全的 API

**接口注入（编译期）+ Mixin 运行期实现**
- `Fluid`：`getLightEmission`、`getBucket`、`getDescriptionId`、`canDrownIn`、`move`
- `ItemStack`：`getAttributeModifiers`、`getSweepHitBox`、`isComponentsPatchEmpty`、`canPerformAction`
- `Slot`：`getSlotIndex`、`setBackground`
- `Item$TooltipContext`：`level()`
- `RecipeManager`：`recipeMap()`
- `RecipeOutput`：带条件的 `accept(...)`、`withConditions(...)`
- `TagEntry`：`isTag/isRequired/getId`
- `DataGenerator`：`getPackOutput()`
- `BlockEntityType`：`getValidBlocks()`
- `Entity`：`getCapability(...)`、`getFluidInteraction()`
- `EntityFluidInteraction`：按 `Fluid` 查询高度/是否浸没
- `BlockEntity`：`getModelData()`、`requestModelDataUpdate()`
- `TagAppender<T>`：`addTags/addOptionalTags`
- `TextureAtlasSprite`：`getPixelARGB`
- `PlayerRenderState`：自定义液体覆盖层（旁表 + `ScreenEffectRendererMixin`）
- `BlockStateModel`：带位置上下文的 `collectParts(...)`
- `Hud`：`getLeftHeight/getRightHeight`（原版无字段，用旁表）
- `LootTable/LootPool`：`getPool(String)`、`setEntries(...)`、池名旁表
- `GuiGraphicsExtractor`：`submitGuiElementRenderState(...)`

**新增兼容类**
- `FluidStackContentsFactory`、`ForFluidStacks`、`FluidSlotDisplay`、`FluidStackSlotDisplay`、`NeoForgeTypes.FLUID_STACK`（带 subtypes）
- `NewDatapackRegistryEvent` 的 `worldRegistry/reloadableRegistry` + `DatapackRegistryBuilder`，转发到 Fabric `DynamicRegistries`
- `FMLLoader`、`ICapabilityProvider`、`RegistryBuilder.onBake`
- `ShapedRecipePatternCompat`（静态补丁无法注入，提供等价访问器）

**同时修复**
- `fabric.mod.json` 中 `Item$TooltipContext` 被 Gradle 模板展开误判的问题（在 `processResources` 提供同名占位键）
- JiJ 版本改为合法 semver：`NeoForgeCompat-1.0.0+26.4.jar`

## 验证结果

```
:neoforgecompat:build  => BUILD SUCCESSFUL
:build (跳过 offline 缺失的测试依赖) => BUILD SUCCESSFUL
产物: build/libs/Mantle-26.4-1.12.20.jar
内嵌: META-INF/jars/NeoForgeCompat-1.0.0+26.4.jar
直接 javac 诊断: neoforgecompat = 0, mantle = 0
```

## 仍需后续处理（运行时功能，非编译问题）
- `NeoForge.EVENT_BUS` / mod 事件总线尚未真正分发，`NewDatapackRegistryEvent.process()` 还未被触发，因此 `LootTableInjector` 的动态注册表内容还不会加载
- `SLOT_DISPLAY` 是动态注册表，当前注册落到 `CustomRegistries`，未真正写入动态注册表（编解码往返可能受影响）
- `LootTableLoadEvent` 尚未由 Fabric `LootTableEvents` 桥接触发

---

**User**

继续

**User**

[18:45:26] [Worker-Main-7/ERROR]: Couldn't parse item model 'mantle:beetroot_soup_bucket' from pack 'mantle': Unknown registry key in ResourceKey[minecraft:client_root / minecraft:item_model_type]: mantle:fluid_container
[18:45:27] [Worker-Main-6/INFO]: Found unifont_jp_patch-17.0.01.hex, loading
[18:45:30] [Render thread/WARN]: Unable to play unknown or empty soundEvent: minecraft:music.menu
[18:45:30] [Signaling/INFO]: Signaling connected
[18:45:37] [Worker-Main-7/ERROR]: Couldn't parse item model 'mantle:honey_bucket' from pack 'mantle': Unknown registry key in ResourceKey[minecraft:client_root / minecraft:item_model_type]: mantle:fluid_container
[18:45:38] [Worker-Main-7/ERROR]: Couldn't parse item model 'mantle:mushroom_stew_bucket' from pack 'mantle': Unknown registry key in ResourceKey[minecraft:client_root / minecraft:item_model_type]: mantle:fluid_container
[18:45:39] [Worker-Main-7/ERROR]: Couldn't parse item model 'mantle:rabbit_stew_bucket' from pack 'mantle': Unknown registry key in ResourceKey[minecraft:client_root / minecraft:item_model_type]: mantle:fluid_container评估这些报错会不会影响实际游戏体验

**Assistant**

## 评估结论

你贴的两条报错性质完全不同：

**1. `Couldn't parse item model 'mantle:*_bucket' ... Unknown registry key: mantle:fluid_container` —— 真实问题，已修复**

- 原因：这是客户端注册时序问题。Mantle 的 `ClientEvents.registerItemModels` 依赖 NeoForge 的 `RegisterEvent` 注册 `mantle:fluid_container` 物品模型类型，但兼容层此前在 `Minecraft` 构造最开头广播事件，那时模组入口点还没执行（`modInitialized=false`），事件被直接跳过。
- 影响：4 个桶物品模型解析失败，会退化成“紫黑缺失模型”。但只有 `honey/mushroom_stew/rabbit_stew/beetroot_soup` 这些**可选流体**被依赖模组启用时才有对应物品，单独装 Mantle 时只是每次重载刷日志，不影响实际体验；装 Tinkers 这类模组后才会看到桶变成缺失模型。
- 修复：把客户端注册/初始化改为在“所有入口点执行完、注册表尚未冻结”时触发（新增客户端 setup 钩子），并修正了注册事件只投递到模组总线、导致 GAME 总线订阅者收不到的问题。同时补上了 `DeferredRegister` 的 NeoForge 语义（未调用 `register(bus)` 的注册器不写入注册表，避免 `MantleFluids` 这种可选流体半注册后 `asItem()` 崩掉）。

**2. `Unable to play unknown or empty soundEvent: minecraft:music.menu` —— 与 Mantle 无关**

- `SoundEvents.MUSIC_MENU` 在 26.4 源码中存在，这条是开发环境 assets 里该声音定义为空/缺失导致的，只表现为菜单音乐不播放，不影响游戏逻辑。

## 本轮验证结果

- 专用服务器：`Done (1.0s)!`，`Loaded 5 fluid container transfers`，无 ERROR（数据重载监听器现在在标签绑定后运行，`neoforge:not` / 标签条件都能正确求值）。
- 客户端：能正常启动到主菜单，物品模型、客户端注册表事件全部成功，上述 `fluid_container` 报错与注册错误均已消失。
- 完整构建通过，产物 `build/libs/Mantle-26.4-1.12.20.jar` 内已包含 `META-INF/jars/NeoForgeCompat-1.0.0+26.4.jar`。

另外，客户端退出时的 `EXCEPTION_ACCESS_VIOLATION ... vulkan_dzn.dll` 是本机 Vulkan/Steam overlay 驱动问题，不是模组代码导致的。

---

**User**

当前地幔移植的功能完整性或者说移植完成度是多少

**Assistant**

## 总体结论

按“能在 Fabric 上加载并正确工作”来衡量，大致可以分成两个维度：

| 维度 | 完成度 |
| --- | --- |
| 编译 / API 面（源码全部对齐 26.4，兼容层 0 错误） | ~100% |
| 启动与加载（服务端/客户端实测可启动、注册表时序正确） | ~95% |
| 核心注册与数据包能力（数据组件、属性、配方序列化器、配料类型、流体转移、标签条件） | ~90% |
| 客户端资源/模型/书系统 | ~75%–80% |
| **跨模组玩法钩子（事件桥接）** | **~30%** |
| 数据生成 / 动态注册表 / Attachment | ~40% |

**综合功能完整度约 60%–65%**：作为“库”已经可用（能加载、能提供注册与数据 API、能读写数据包），但**很多依赖游戏事件的 Mantle 功能在 Fabric 上目前是空转的**。

## 已经实测生效的部分

- 服务端/客户端都能启动；`neoforgecompat` 以 JiJ 嵌入且 mixin 全部应用成功。
- 注册时序：延迟注册器、`RegisterEvent`、`RegisterCapabilitiesEvent`、`EntityAttributeModificationEvent`（含 `DefaultAttributes` 合并）、`RegisterPayloadHandlersEvent`、`NewDatapackRegistryEvent` 均按 NeoForge 顺序在冻结前广播。
- 数据包：`AddServerReloadListenersEvent` 在**标签绑定后**运行，`neoforge:*` 条件（`not/and/or/mod_loaded/item_exists/tag_empty/tag_filled`）补全；实测 `Loaded 5 fluid container transfers`。
- 客户端：客户端注册表事件、物品模型类型（`mantle:fluid_container` 等）、`AddClientReloadListenersEvent`、`RegisterClientExtensionsEvent`、烘焙期 `RegisterFluidModelsEvent` 正常。
- 服务端命令（`/mantle`）与网络包注册、配置加载正常。

## 主要缺口（事件类已实现，但没有任何地方触发）

- [LootTableInjector.java](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/loot/LootTableInjector.java#L33) 的 `LootTableLoadEvent`：**全局战利品修改完全不生效**（`add_entry` / `replace_item`）。
- [MantleEvents.java](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/MantleEvents.java) 的 `LivingDeathEvent` / `LivingDropsEvent` / `EntityLeaveLevelEvent`：**灵魂绑定、副手冷却清理不生效**。
- [MantleAttributes.java](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/registration/MantleAttributes.java#L32-L36) 的 `LivingKnockBackEvent` / `LivingExperienceDropEvent` / `BlockDropsEvent` / `EnchantedEntityLootEvent`：**击退倍率、经验倍率、抢夺/时运加成全部无效**（属性注册了但没人用）。
- `PlayerInteractEvent.RightClickBlock`（[Mantle.java](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/java/slimeknights/mantle/Mantle.java#L139)）：**讲台成书交互不生效**。
- `RenderGuiLayerEvent`：**量表提示、额外血量、副手攻击指示器都不渲染**。
- `RegisterRenderPipelinesEvent`（`ClientHooks.registerRenderPipelines` 无调用者）：**自定义着色器管线未注册**，一旦有流体走 fullbright 渲染路径可能出错。
- `RegisterClientCommandsEvent`：**`/mantle book`、`/mantle sources` 等客户端命令不存在**。
- `RecipesReceivedEvent` 未广播、`OnDatapackSyncEvent.sendRecipes` 只记录不发送：**客户端同步配方为空**，书里的配方页会缺内容。
- `BuildCreativeModeTabContentsEvent`、`RegisterCauldronFluidContentEvent`：可选流体的创造栏/炼药锅内容不生效。
- 动态注册表只落到 `CustomRegistries`，`onBake` 回调未执行；`AttachmentType` 没有真实持久化/同步。
- 数据生成只接了服务端 `GatherDataEvent.Server`；客户端数据（流体贴图、方块模型、粒子图集）未接。

## 建议的收尾优先级

1. **游戏事件桥接**：`LivingDeath`/`LivingDrops`/`BlockDrops`/`PlayerInteract`/`LootTable`（用 Fabric 的 `ServerLivingEntityEvents`、`UseBlockCallback`、`LootTableEvents` 映射），这一步能一次性把灵魂绑定、属性加成、战利品注入、讲台激活。
2. **配方同步**：在 `OnDatapackSyncEvent` 里真正发 `RecipesReceivedEvent` 对应包，客户端补 `RecipesReceivedEvent`。
3. **客户端补全**：`RenderGuiLayerEvent`（HUD 层 mixin）、客户端命令、着色器管线。
4. **动态注册表/Attachment** 落真实注册表与 NBT 持久化。
5. 客户端数据生成接入。

简言之：**“能跑、能注册、能读数据包”这部分基本完成；影响实际玩法的那一半事件桥接还没做，所以整体约 60%–65%，对匠魂本体来说还不足以直接运行。**

---

**User**

先把我们实现的Neoforge包名开头改为cn，以防止未来kilt模组的冲突，modid改为neoforgeapi-fabric

**Assistant**

已完成重命名，并做了完整验证。

## 改动内容

**1. 包名 `net.neoforged.*` → `cn.neoforged.*`**
- 移动了兼容层源码目录：`neoforgecompat/src/main/java/net` → `.../java/cn`
- 共更新 434 个文件（兼容层 + Mantle 的全部 import/全限定引用），`net.neoforged` / `net/neoforged` 残留为 0
- 同步更新了接口注入清单（[fabric.mod.json](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/resources/fabric.mod.json) 里 `cn/neoforged/...`）、`neoforgecompat.mixins.json` 的 `"package"` 字段
- `mezz.jei.api.neoforge`（JEI 自己的包）保持不动

**2. modid `neoforgecompat` → `neoforgeapi-fabric`**
- 兼容层 [fabric.mod.json](file:///d:/Mantle-Unofficial-26.1-Port-26.4/neoforgecompat/src/main/resources/fabric.mod.json) 的 `id`
- Mantle [fabric.mod.json](file:///d:/Mantle-Unofficial-26.1-Port-26.4/src/main/resources/fabric.mod.json) 的 `depends`
- `EventBusSubscriberScanner.COMPAT_ID`
- 自定义入口点键 `neoforgecompat:prelaunch` → `neoforgeapi-fabric:prelaunch`
- Gradle `group` → `cn.neoforged.compat`

**3. 清理了两个会“复活旧包名”的缓存**
- Loom 的接口注入会把接口名写进缓存过的 Minecraft jar：清掉 `.gradle/loom-cache/minecraftMaven` 后重新生成，确认现在只剩 `cn.neoforged...IFluidExtension` 等
- 删除了 `neoforgecompat/build/libs` 里重命名前遗留的旧 jar，避免重复注入

## 验证结果

- `gradlew build -x test`：BUILD SUCCESSFUL
- 服务端：`neoforgeapi-fabric 1.0.0+26.4` 正常加载，`Done (1.0s)!`，`Loaded 5 fluid container transfers`，无异常
- 客户端：4 个 `@EventBusSubscriber` 注册成功，资源/图集加载完成，无 mixin、注册表、模型解析错误

## 需要注意的连带影响

- 兼容层现在提供的是 `cn.neoforged.*`，**直接拿 NeoForge 编译产物（引用 `net.neoforged.*`）的模组不能直接运行**，需要针对 `cn.neoforged.*` 重新编译——这正是为了给 Kilt 让出 `net.neoforged` 命名空间。
- 以下名称未改（不影响冲突）：Gradle 子项目目录 `neoforgecompat/`、产物文件名 `NeoForgeCompat-1.0.0+26.4.jar`、日志通道 `NeoForgeCompat/*`、mixin 方法前缀 `neoforgecompat$...`。需要的话可以一并改成 `neoforgeapi-fabric` 风格。

---

