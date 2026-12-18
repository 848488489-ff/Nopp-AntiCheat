# Nopp

**[English](README.md) | 简体中文**

**Nopp** 是一个原创的多版本 Minecraft 反作弊插件，适用于 Paper/Spigot 服务器。代码完全原创（不含 Grim / NoCheatPlus / Vulcan 代码），专为检测**经由协议转换器（如 ViaVersion）**连接的现代作弊而设计：插件本身运行在 1.8.8 服务器上，却能持续检测 1.8 一直到 26.x 的客户端。

- **移动模拟**——纯原版物理预测器（跳跃 0.42、重力 0.08、空气阻力 0.98、摩擦 0.91/0.6），而非朴素的每包速度上限。
- **抗地面谎报**——客户端一面声称 `onGround=true` 一面持续上升时，判定为滞空，使 vanilla-fly 无法重置重力模拟。
- **高延迟鲁棒**——用**净位移窗口**替代逐包差值比较，使 ViaVersion 背后 2 秒 RTT 的包乱序不再产生误判。
- **防崩服**——非法坐标（NaN / Infinity / 越界）与包洪水**立即惩罚**（踢出，可选封 IP）。
- **Setback**——确认违规时将玩家拉回最后一个合法位置，而非仅告警。

## 支持版本

- **服务器**：Paper/Spigot **1.8.8**（编译目标；因只引用 1.8 时代的 API 符号、新 API 通过反射访问，可在 1.8 及以上版本加载）。
- **客户端**：**1.8 - 26.x**（经 ViaVersion 或类似转换器）。核心移动常量在所有受支持客户端间稳定，因此同一套检测适用于全部版本。

## 检查集（24 项）

移动：`speed-a`、`speed-b`、`fly`、`nofall`、`velocity`、`step`、`scaffold`、`vclip`、`jesus`、`strafe`、`groundspoof`、`airspeed`、`verticalmotion`、`bhop`。
战斗：`reach`、`killaura`、`aim`、`autoclicker`。
玩家：`badpackets`、`timer`、`fastbreak`、`fastplace`。
利用：`crash`、`flood`。

## 需要搭配主反作弊使用

> **Nopp 是附加/补充层，而非独立反作弊。** 它设计为**配合主反作弊**（例如 Grim、NoCheatPlus，或你自己的主反作弊）**一起使用**。Nopp 在主反作弊更广的覆盖之上，叠加移动模拟、抗地面谎报、高延迟鲁棒的净位移检测、setback 与立即崩服防护。请勿将其当作完整反作弊的替代品。

## 环境要求

- 构建需要 **Java 21**（产物目标为 Java 8）。
- 服务器需安装 **PacketEvents** 插件（外部运行时依赖，2.15.x）。

## 构建

```bash
gradle jar
# 产物：build/libs/Nopp.jar
```

- Gradle **9.9.3**、JDK **21**、`--release 8`。
- `compileOnly`：`spigot-api 1.8.8-R0.1-SNAPSHOT`、`packetevents-api 2.15.1`、`gson 2.10.1`。
- PacketEvents **不打入** jar；由服务器提供（`depend: [packetevents]`）。

## 安装

1. 将 `packetevents` 与 `Nopp.jar` 放入服务器 `plugins/` 目录。
2. 启动服务器。`config.yml` 会生成于 `plugins/Nopp/`。
3. 用 `/nopp checks <玩家>` 验证。

## 命令

```
/nopp alerts              切换告警输出（权限 nopp.alerts）
/nopp info                插件与服务器信息
/nopp checks [玩家]       列出检查与累计违规次数
/nopp reset [玩家]        重置违规等级
/nopp reload              重载 config.yml 并重新注册检查
/nopp setback <玩家>      将玩家拉回最后一个合法位置
/nopp punish <玩家>       手动惩罚玩家
/nopp debug <玩家>        实时豁免 / 移动诊断
```

## 配置要点（`config.yml`）

- `checks.*.enabled`——开关 24 项检查中的任意一项。
- `setback` / `min-vl-to-setback`——确认违规后的拉回行为。
- `immediate-punish`——为 `true` 时，crash/flood 类除踢出外还会执行 `immediate-punish-commands`（踢出 + 封 IP）。
- `flood-max-packets` / `flood-seconds`——包洪水检测阈值。
- `exempt.velocity-ticks`——服务器击退保持豁免的时长。
- `movement-tolerance` / `ping-tolerance`——基础与延迟容差（ping 部分已封顶）。

## 设计说明

- `net.nopp.ac.util.Physics` 集中管理原版常量，并提供版本分界点（游泳 1.13+、鞘翅 1.9+、攀爬 1.14+），避免任何检查硬编码版本特定值。
- `net.nopp.ac.util.Mat` / `Potions` **按名称**解析 1.8 之后的方块与药水效果，使 jar 能以 1.8 API 编译、又在运行时理解新内容。
- 移动核心（`MovementProcessor`）计算可靠的 `realGround` 标志（onGround + 脚下有方块 + 非持续上升）与纯物理竖直预测，再喂给各检查。
- Speed/AirSpeed/Fly 采用**窗口净位移**；高延迟下乱序包会相互抵消，而持续的作弊方向会不断累积。

## 许可

本项目以 [The Unlicense](https://unlicense.org) 释入**公有领域**（不同于 Grim / NoCheatPlus 的 GPL-3.0）。你可以无限制地复制、修改、发布、使用、出售或分发，无论商业与否。
