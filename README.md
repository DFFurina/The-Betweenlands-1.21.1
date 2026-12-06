# The Betweenlands — NeoForge 1.21.1

Unofficial port of [The Betweenlands](https://github.com/Angry-Pixel/The-Betweenlands) to **Minecraft 1.21.1 / NeoForge 21.1.208**.

Based on the upstream `1.21-port` / `1.21-worldgen` work, with the remaining gaps filled in and the resources regenerated from datagen.

## 主要内容

- **完整移植的维度**：The Betweenlands 维度、群系、地形生成、结构（Wight Fortress、Sludgeon、Cragrock Tower、Dungeon、Spirit Tree 等）全部可用。
- **数据驱动**：方块状态、方块/物品模型、语言文件、配方、战利品表、成就、世界生成配置全部由 datagen 生成（`runData`）。
- **内容**：750+ 方块、540+ 物品、130 种实体，Herblore/药学、装备腐蚀、Amphibious Armor、Animator、Purifier、Censer、Smoking Rack、Steeping Pot 等系统。
- **兼容**：JEI、EMI、Jade、Flan。

## 环境要求

| 项目 | 版本 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.208 |
| Java | 21 |
| Gradle | 8.8（wrapper 自带） |

## 构建

```bash
./gradlew build
```

产物在 `build/libs/thebetweenlands-4.0.jar`，服务端包是 `thebetweenlands-4.0-server.jar`。

重新生成资源：

```bash
./gradlew runData
```

> 输出目录是 `src/generated/resources`，运行时和 `src/main/resources` 合并。

## 安装

把 jar 丢进 `mods/` 即可，客户端和服务端都要装。

## 已知问题

以下内容在原版 1.12.2 里存在，但这个移植版本还没做完（源码里留了 `//` 占位）：

- **Draeton**（飞艇）：物品和配方在，实体/拖拽物理/升级 GUI 未接回来
- **Sludge Menace**：音效和字幕已就位，实体、模型、渲染器未移植
- **Grappling Hook**（抓钩）：物品贴图与音效已就位，物品/绳索节点实体未移植
- **Rope Node**（攀爬绳节点）、**Ring of Flight**、**Resurrection**：尚未移植
- **Boulder Sprite** 的巢穴机制（钻进地下、从洞里滚出来）没做 —— 1.12 靠自定义方块碰撞实现，1.21 里对应 API 不存在；身体上的石钟乳目前也不渲染
- **Diagonal Energy Barrier** 暂时用简化模型（1.12 的 connected-texture 特殊模型体系在 1.21 里没有对应实现）

已经补完的：巨型蟾蜍（含驯服/骑乘/游泳）、巨石精灵（滚动攻击、撞墙破坏、战利品按石钟乳数量计算、`bouldery_bois` 成就触发）、全部方块名与物品名的语言条目、缺失的 blockstate/模型（吊饰、绳子、粗玻璃板、斜向能量屏障）、`crag_spires` 地形特性的 `BiomeFilter`、`weedwood_fishing_rod` 模型里多余的括号。

除上面这些，其余内容已按 1.12.2 的完整度移植，`gradlew build` 与 `gradlew runData` 均通过。

## 致谢

- **Angry Pixel** 团队与所有参与 The Betweenlands 的开发者 —— 美术、音效、模型、代码全部来自他们
- 上游 `1.21-port`、`1.21-worldgen`、`1.21-experiments` 分支的作者们，这个仓库是在他们的工作基础上补完的
- 原版 1.12.2 版本的贡献者名单见上游仓库 `CREDITS.txt`
