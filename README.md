# CustomEnchants — 自定义附魔插件

适用于 **Minecraft 1.12.2** (Spigot/Paper 服务端)

##  插件简介

增加了 **13 种** 全新的原版风格附魔，包含完整的 GUI 管理界面、配置文件支持和事件监听系统。

##  附魔列表

| 附魔 | 英文ID | 适用物品 | 最大等级 | 效果描述 |
|------|--------|----------|----------|----------|
| ⚡ 雷霆 | `lightning_strike` | 剑 | III | 攻击时有概率召唤闪电劈中目标 |
| ❤ 生命偷取 | `life_steal` | 剑 | IV | 造成伤害时按比例恢复生命值 |
| 💥 爆破射击 | `explosive_shot` | 弓 | II | 箭矢命中时产生爆炸 |
| 🎒 末影背包 | `telepathy` | 镐/斧/锹 | I | 挖掘方块时掉落物直接进入背包 |
| ❄ 冰霜行者 | `frozen_step` | 靴子 | II | 走过水面时结冰 |
| ☠ 剧毒 | `venomous` | 剑 | III | 攻击附加中毒效果 |
| 🔗 灵魂绑定 | `soulbound` | 任意 | I | 死亡时该物品不会掉落 |
| ⛓ 链式闪电 | `chain_lightning` | 剑 | III | 攻击时闪电链弹射到附近多个敌人 |
| 💢 毁灭性打击 | `critical_strike` | 剑/斧 | III | 概率造成 1.5x~2.5x 多倍伤害 |
| 👻 影袭 | `shadow_strike` | 剑 | I | 传送至目标背后并造成额外伤害 |
| 🌌 虚空行者 | `void_walker` | 靴子 | I | 掉入虚空时传送回安全位置 |
| ✨ 经验收割 | `experience_harvest` | 剑/镐 | III | 击杀生物和挖掘矿物获得额外经验 |
| 🧲 磁性 | `magnetic` | 靴子 | III | 自动吸引附近掉落物到身边 |

##  命令

| 命令 | 权限 | 说明 |
|------|------|------|
| `/ce help` | `customenchants.use` | 查看帮助 |
| `/ce list` | `customenchants.use` | 查看所有附魔列表 |
| `/ce gui` | `customenchants.gui` | 打开附魔 GUI |
| `/ce enchant <id> <等级>` | `customenchants.enchant` | 为手持物品添加附魔 |
| `/ce reload` | `customenchants.reload` | 重载配置文件 |

##  权限

- `customenchants.use` — 基本使用 (默认: true)
- `customenchants.gui` — 打开 GUI (默认: true)
- `customenchants.enchant` — 附魔命令 (默认: op)
- `customenchants.reload` — 重载配置 (默认: op)
- `customenchants.*` — 所有权限 (默认: op)

## ⚙ 配置文件

`plugins/CustomEnchants/config.yml` 支持：

- 开关/禁用单个附魔
- 自定义每个附魔的：名称、最大等级、触发概率、冷却时间、描述、适用物品
- GUI 标题和尺寸
- 消息前缀和文本
- 粒子/音效开关

##  技术架构

```
com.andjie.customenchants/
├── api/              # API 层 — 核心抽象和枚举
│   ├── CustomEnchantment.java   # 自定义附魔抽象基类
│   ├── EnchantmentRarity.java    # 附魔稀有度枚举
│   └── EnchantmentTrigger.java   # 附魔触发条件枚举
├── enchant/          # 附魔系统
│   ├── EnchantmentManager.java   # 附魔注册/管理
│   ├── EnchantmentRegistry.java   # 附魔注册表
│   └── enchantments/              # 具体附魔实现
├── gui/              # GUI 界面
├── command/          # 命令处理
├── listener/         # 事件监听
├── config/           # 配置管理
└── util/             # 工具类
```

##  构建方法

```bash
# 要求: JDK 8+、Maven 3+
mvn clean package
```

构建产物在 `target/CustomEnchants-1.0.0.jar`，放入服务端的 `plugins/` 目录即可。

##  开发扩展

如需添加新的自定义附魔：

1. 在 `enchant/enchantments/` 下新建类，继承 `CustomEnchantment`
2. 实现 `onTrigger()` 方法
3. 在 `EnchantmentRegistry` 的 `registerEnchantments()` 中注册
4. 在 `config.yml` 中添加对应配置项
