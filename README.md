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

## 测试

CI 在 `.github/workflows/ci.yml`，push 到 `main` 或手动触发（`gh workflow run ci.yml`）。三个 job：

- **build**：`./gradlew build`
- **server**：`runServer` 跑到 `Done`，用 RCON 执行 `.github/scripts/server_smoke.py`（force-load 区块、放方块、召唤实体，5 秒后确认实体还在），最后检查日志没有 tick 异常
- **client**：Xvfb + Mesa 软件渲染下跑 `runClient`。同一 job 里先用 server 生成一个测试世界并复制到 `run/saves/testworld`，客户端通过 `-PquickPlayWorld=testworld`（系统属性 `thebetweenlands.quickPlayWorld`）自动进入单人世界，等到 `Starting integrated minecraft server` 后截图并检查日志

客户端验证只能走 CI：没有 OpenGL 驱动的机器上 `runClient` 会报 `WGL: The driver does not appear to support OpenGL`。

## 安装

把 jar 丢进 `mods/` 即可，客户端和服务端都要装。

## 已知问题

以下内容在原版 1.12.2 里存在，但这个移植版本还没做完（源码里留了 `//` 占位）：

- **Draeton**（飞艇）：核心实体、拖拽物理、拉手/锚部件、漏气、燃料与升级槽、右键放出并上船、车身/气球/吊索/升级部件/泄漏孔渲染、升级 GUI、部件位置与漏气点的网络同步、三种拉手生物（奇罗姆/蜻蜓/萤火虫，复用原生物渲染器）都已移植。GUI 使用 1.12 的四页 `draeton_upgrades_*` 贴图，槽位按 `ContainerDraetonUpgrades` 的 182×256 布局排布（燃料口放在 1.12 地图槽的位置，1.21 的地图功能未移植）；气球与升级部件位置需要实机微调
- **Ring of Dispersion 的相位**：有 `noPhysics` 穿墙、300 tick 上限、回传与冷却。相位视觉按 1.12 `ScreenRenderHandler` 移植：视角被方块遮挡时全屏遮罩（`ring_of_dispersion_overlay.png`）从上下滑入，另有 `ring_of_dispersion_indicator_overlay.png` 进度指示；1.12 那层「用 framebuffer 重新渲染周围方块」的步骤没做，改用黑底 + 贴图模拟
- **Diagonal Energy Barrier**：模型改用 `thebetweenlands:connected_texture`（1.12 的 `diagonal_energy_barrier.json` 直译，`flipped` 两份模型），碰撞改为 1.12 的四段 0.25 宽斜向碰撞柱
- **Sludge Menace** 的已知差异：1.21 没有 multipart dummy 实体，`POKE` 的「吸住并骑在尖端」改成尖端 3.5 格内持续拽拉 + 伤害 + 回血（能自己走出去，没有骑在尖端的视觉）；出场时的三层衰减洞环没画；掉落表只保留 `ring_of_dispersion` 和 `amulet_slot`，节日糖果/肉馅饼分支没做
- **Grappling Hook**（抓钩）的收放绳：1.21.1 的服务端只同步跳跃/潜行，拿不到前进/后退输入，服务端用「跳跃收绳、跳跃+潜行放绳」近似；单机下摆动与前后键甩绳按原版生效。悬挂时的身体倾斜已接回（`GrapplingHookHandler`），但还没有实机进世界验证手感。攀爬绳的节点本体（1.12 的 `ModelRopeNode`）没有模型，只渲染绳段
- **Boulder Sprite 的巢穴**：做的是简化版——`FindHideoutGoal` 随机找周围实心方块（旁边要有空气当入口），走过去后用 `noPhysics + setInvisible` 钻进去藏着；`RollFromHideoutGoal` 在隐藏状态下发现目标就现身并 `startRolling` 冲出来。**没有做**：1.12 的 `IEntityCustomBlockCollisions` 自定义碰撞（现在靠 `noPhysics` 近似）、钻入/钻出的过渡动画、`AIFindRandomHideoutFlee`（残血时更频繁找巢穴）；身体上的石钟乳目前也不渲染
- **Ring of Gathering** 在 1.12 分支里没有对应类，1.21 里仍是空物品

已经补完的：抓钩（发射、绳索节点链、悬挂/收放绳、节点间碰撞伤害、绳索与钩头渲染、升级耐久与配方）、攀爬绳（放置/延长/自动连接、断裂回收、绳灯方块、`spelunking` 成就）、Simulacrum 复活（`EntityResurrection` 倒计时重新生成实体）、飞行之戒（1.12 的 `ring_of_flight` 类，显示名 Ring of Ascent：装备后允许飞行、离地 3.5 格限高、飞行时消耗耐久、卸下即收回飞行能力）、穿墙之戒（潜行进入相位、`noPhysics` 穿墙、300 tick 上限、超时/松手回传并进冷却）、Sludge Menace（七态动作状态机、五种隆起生成、Boss 条、BGM、屏幕震动、死亡动作与经验）、Draeton（飞艇全套）、巨型蟾蜍（含驯服/骑乘/游泳）、巨石精灵（滚动攻击、撞墙破坏、战利品按石钟乳数量计算、`bouldery_bois` 成就触发）、全部方块名与物品名的语言条目、缺失的 blockstate/模型（吊饰、绳子、粗玻璃板、斜向能量屏障）、`crag_spires` 地形特性的 `BiomeFilter`、`weedwood_fishing_rod` 模型里多余的括号。

除上面这些，其余内容已按 1.12.2 的完整度移植，`gradlew build` 与 `gradlew runData` 均通过。

## 致谢

- **Angry Pixel** 团队与所有参与 The Betweenlands 的开发者 —— 美术、音效、模型、代码全部来自他们
- 上游 `1.21-port`、`1.21-worldgen`、`1.21-experiments` 分支的作者们，这个仓库是在他们的工作基础上补完的
- 原版 1.12.2 版本的贡献者名单见上游仓库 `CREDITS.txt`
