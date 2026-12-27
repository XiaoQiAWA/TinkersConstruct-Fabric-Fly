# Tinkers' Construct Unofficial 26.4 Fabric Port

把 [Tinkers' Construct](https://github.com/SlimeKnights/TinkersConstruct)（匠魂）及其前置 [Mantle](https://github.com/SlimeKnights/Mantle)
移植到 **Minecraft 26.4 / Fabric** 的非官方版本。

NeoForge API 兼容层已独立为单独仓库 [NeoForgeCompat-Fabric](https://github.com/XiaoQiAWA/NeoForgeCompat-Fabric)，
在 Fabric 上提供 `cn.neoforged.*` 命名空间，使上游 NeoForge 形态的代码可以基本原样编译、运行。
本仓库通过内置本地 Maven 仓库 `repo/` 中的预编译 `neoforgecompat-1.0.0+26.4.jar` 作为依赖，并随 Mantle 以 jar-in-jar 方式打包。

- 仓库：<https://github.com/XiaoQiAWA/TinkersConstruct-Fabric-Fly>
- 发布页：<https://github.com/XiaoQiAWA/TinkersConstruct-Fabric-Fly/releases>

## 环境要求

| 项目 | 版本 |
| --- | --- |
| Minecraft | `26.4` |
| Fabric Loader | `0.20.1` 或更高 |
| Fabric API | `0.169.3+26.4` 或更高 |
| Java | `25` |
| JEI | `32.2.0.2` 或更高（可选） |

## 安装

1. 为 26.4 安装 Fabric Loader 与 Fabric API。
2. 从 Releases 下载 `TinkersConstruct-26.4-3.13.0-3in1.jar`，放入 `mods/`。
3. 该 jar 是**三合一**包，已内置 `mantle`、`tconstruct` 与兼容层 `neoforgeapi-fabric`，
   不需要再单独安装这几个模组，也不要混用旧版本。
4. 安装 JEI 后会自动启用配方界面（熔化、合金、铸造、工具强化等分类）。

## 仓库结构

| 模块 | 说明 |
| --- | --- |
| `mantle` | Mantle 公共库：流体、配方、数据加载、书、GUI 框架等 |
| `tconstruct` | 匠魂本体：工具、材料、冶炼炉、铸造、JEI 分类等 |
| `repo/` | 本地 Maven 仓库，存放预编译的 NeoForge API 兼容层（mod id `neoforgeapi-fabric`）jar 与 POM |

## 构建

需要 JDK 25。兼容层已预编译并随仓库提供，直接构建即可，无需额外拉取兼容层源码。

```powershell
# Windows
.\gradlew.bat :tconstruct:build3in1jar
```

```bash
# Linux / macOS
./gradlew :tconstruct:build3in1jar
```

产物：`tconstruct/build/libs/TinkersConstruct-26.4-3.13.0-3in1.jar`

开发环境运行客户端：

```powershell
.\gradlew.bat :tconstruct:runClient
```

重新生成数据（输出到 `tconstruct/src/generated`，属于构建输入）：

```powershell
.\gradlew.bat :tconstruct:runDatagen
```

推送到 `main` 会自动触发 GitHub Actions 构建；推送 `v*` 标签会构建并发布 Release 资产。

## 与上游的差异

- NeoForge 侧 API 全部由独立的兼容层提供，不改写 Mantle / Tinkers 的原始逻辑结构。
- 兼容层包名统一为 `cn.neoforged.*`（上游为 `net.neoforged.*`），仅做命名空间替换。
- JEI 集成使用原生 Fabric API 实现。
- 26.4 中缺失或改变的原版行为，通过 Mixin 在兼容层补齐，例如：
  工具变换数据组件、方块能力缓存、GUI 渲染提取、液体模型与着色、实体预览等。
- 与同时向 `Item` / `ItemStack` 注入同名默认方法的模组（如 SophisticatedCore）存在冲突风险，
  已通过 Mixin 将冲突方法固化为目标类的具体实现来规避。

## 已知限制

- 仅适配上表所列版本，其他 Minecraft / Fabric 版本不保证可用。
- 兼容层覆盖的是本模组实际用到的 NeoForge API 子集，并非完整实现。
- 客户端与服务端需要使用同一份构建产物。

## 问题反馈

请在 [Issues](https://github.com/XiaoQiAWA/TinkersConstruct-Fabric-Fly/issues) 反馈，并附上：

- Minecraft、Fabric Loader、Fabric API、本模组（以及 JEI）的版本
- 复现步骤与预期结果
- `logs/latest.log` 或 `crash-reports/` 中的相关日志

这是非官方移植版，**请不要把本移植的问题提交到 SlimeKnights 上游仓库**。

## 许可证

本移植版及其修改继续使用 [MIT License](LICENSE)。
Tinkers' Construct、Mantle 的原始版权归 SlimeKnights 及其贡献者所有。
