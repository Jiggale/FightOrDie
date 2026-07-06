# Fight Or Die — 文字 RPG 游戏

> 个人独立开发的文字 RPG 游戏 | 2024.09 – 2024.12  
> Java · Maven · OOP · 策略模式 · 状态机 · A* 寻路

## 🎮 游戏概述

**Fight Or Die** 是一款基于命令行的文字 RPG 游戏，玩家在随机生成的世界中探索场景、对抗怪物、收集装备、完成任务，目标是生存并不断变强。

## 📐 系统架构

```
┌──────────────────────────────────────────────┐
│                  GameEngine                   │
│         (游戏主循环 + 状态机驱动)               │
├──────────┬──────────┬──────────┬─────────────┤
│ 战斗系统  │  AI系统  │ 事件系统  │  成就系统    │
│ Combat   │ A*寻路   │ EventBus │ Achievement │
│ Strategy │ Monster  │ Player   │             │
│ Pattern  │ Controller│ Event   │             │
├──────────┴──────────┴──────────┴─────────────┤
│         实体层 (Entity Layer)                  │
│  Player │ Monster │ Item │ Equipment │ Skill  │
├──────────────────────────────────────────────┤
│         持久化 (Save/Load via JSON)            │
└──────────────────────────────────────────────┘
```

## 🧩 核心系统设计

### 1. 战斗系统（策略模式）

```
CombatStrategy (接口)
├── NormalAttackStrategy   — 普通攻击（计算攻防差 + 暴击判定）
├── DefenseStrategy        — 防御姿态（减伤 + 反击机会）
├── HealStrategy           — 治疗（消耗道具/技能）
└── AIActionStrategy       — 怪物AI决策（根据血量/状态选择策略）
```

- 战斗公式：`伤害 = (攻击力 × 技能倍率 - 防御力) × 暴击系数`
- 怪物 AI 基于状态机切换策略：血量 < 30% 时倾向防御，玩家防御时使用破防技能

### 2. AI 系统（A* 寻路 + 状态机）

- **AStarPathfinding**：怪物在地图中使用 A* 算法追踪玩家位置
- **MonsterAIController**：7 种 AI 状态（巡逻、追踪、战斗、逃跑、治疗、狂暴、死亡）
- 多怪物协同：同场景怪物共享仇恨，触发围攻行为

### 3. 事件驱动架构（EventBus）

所有游戏事件通过 EventBus 解耦：
```
玩家攻击 → CombatEvent 发布 → 成就系统监听（累计击杀）
                             → UI 更新
                             → 音效触发
```

### 4. 成长与养成体系

| 系统 | 设计思路 |
|------|---------|
| **等级成长** | 经验值曲线采用递减收益模型，前期快速成长、后期需策略搭配 |
| **装备系统** | 武器/防具/饰品三槽位，品质分级（普通→稀有→史诗），词缀随机组合 |
| **技能树** | 玩家升级解锁技能点，战斗/防御/辅助三方向，支持重置 |
| **成就系统** | 15+ 成就，分探索/战斗/收集/隐藏四类，监控游戏行为自动触发 |
| **状态效果** | 中毒、灼烧、冰冻、眩晕等 Buff/Debuff，影响战斗策略选择 |

### 5. 持久化系统

- JSON 格式存档：Player + Monster + Item + 成就进度
- 支持 3 个存档位，含存档时间戳与校验码

## 🛠 技术亮点

| 技术 | 应用 |
|------|------|
| **策略模式** | 战斗行为解耦，新增技能无需修改现有代码 |
| **状态机** | GameStateMachine 管理 8 种游戏状态流转 |
| **对象池** | 怪物/Bullet 复用，减少 GC 压力 |
| **EventBus** | 发布-订阅模式，系统间零耦合 |
| **Builder 模式** | Player/Monster/Item 构造灵活、代码可读 |
| **单元测试** | PlayerTest / CombatTest / AdvancedFeatureTest |

## 🚀 运行

```bash
mvn compile exec:java -Dexec.mainClass="com.fod.FOD"
```

## 📁 项目结构

```
src/main/java/com/fod/
├── entity/          # Player, Monster, Item, Equipment, Skill, StatusEffect
├── system/
│   ├── combat/      # 战斗策略（策略模式）
│   ├── ai/          # A*寻路 + 怪物AI控制器
│   ├── event/       # EventBus 事件系统
│   ├── state/       # 状态机
│   ├── persistence/ # 存档/读档
│   ├── pool/        # 对象池
│   ├── achievement/ # 成就系统
│   ├── engine/      # 游戏主引擎
│   └── factory/     # 实体工厂
├── io/              # 输入处理
└── config/          # 游戏配置
```

## 📝 策划文档

- [FOD 开发文档说明书](./FOD开发文档说明书.docx)
- [测试文档](./测试.docx)
