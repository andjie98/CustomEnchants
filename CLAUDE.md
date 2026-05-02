# CustomEnchants — AI 辅助开发手册

## 速查

| 项目 | 值 |
|------|-----|
| MC 版本 | 1.12.2 Paper (Paper-1620) |
| API | spigot-api 1.12.2-R0.1-SNAPSHOT (provided) |
| Java | 1.8 target (JDK 11) |
| 主类 | `com.andjie.customenchants.CustomEnchantsPlugin` |
| 命令 | `/customenchant` (别名 `/ce`, `/customench`) |
| 构建 | `mvn clean package` → `target/CustomEnchants-1.0.0.jar` |
| 测试服 | `E:\mc-server\1.12.2test\` → `java -jar paper-1.12.2-mcres.cn.jar --nojline` |
| 附魔数 | 13 (5 主动型 + 5 标记型 + 3 混合) |

## 文件清单

```
C:\Users\andjie\Documents\MinecraftPlugins\CustomEnchants\
├── pom.xml
├── CLAUDE.md
├── README.md
├── src/main/resources/
│   ├── plugin.yml                      # name/commands/permissions
│   └── config.yml                      # 默认配置 (首次生成到 plugins/CustomEnchants/)
└── src/main/java/com/andjie/customenchants/
    ├── CustomEnchantsPlugin.java       # 入口: 按顺序初始化各组件, 磁性定时任务, PlayerQuit清理
    ├── api/
    │   ├── CustomEnchantment.java      # 抽象基类, 7个final字段, abstract onTrigger()
    │   ├── EnchantmentRarity.java      # COMMON/UNCOMMON/RARE/LEGENDARY → ChatColor
    │   └── EnchantmentTrigger.java     # 7种触发条件枚举
    ├── enchant/
    │   ├── EnchantmentManager.java     # 核心: registerAll/applyEnchant/getEnchantsOnItem/冷却
    │   └── enchantments/
    │       ├── LightningStrike.java    # MELEE, 3级, 12%, CD5s → strikeLightning
    │       ├── LifeSteal.java          # MELEE, 4级, 20%, CD0s → 5%/级吸血
    │       ├── Venomous.java           # MELEE, 3级, 18%, CD2s → 中毒 3/5/7s
    │       ├── ChainLightning.java     # MELEE, 3级, 20%, CD2s → 弹射 3/5/7 敌
    │       ├── CriticalStrike.java     # MELEE, 3级, 15%, CD0s → 1.5/2.0/2.5x
    │       ├── ShadowStrike.java       # MELEE, 1级, 25%, CD8s → 传送+6伤
    │       ├── ExplosiveShot.java      # PROJECTILE, 2级, 25%, CD3s → 爆炸
    │       ├── Telepathy.java          # BLOCK_BREAK, 1级, 100% → MARKER
    │       ├── FrozenStep.java         # PLAYER_WALK, 2级, 100%, CD1s → 结冰
    │       ├── Soulbound.java          # PLAYER_DEATH, 1级, 100% → MARKER
    │       ├── VoidWalker.java         # PLAYER_HURT, 1级, 100%, CD30s → MARKER
    │       ├── ExperienceHarvest.java  # BLOCK_BREAK, 3级, 100% → MARKER
    │       └── MagneticAura.java       # PLAYER_WALK, 3级, 100% → MARKER
    ├── config/
    │   └── ConfigManager.java         # config.yml 读取 → EnchantConfig缓存, getMessage/getGuiTitle
    ├── gui/
    │   └── EnchantGUI.java            # 3行封装Inventory, 稀有度材质, 动态标题
    ├── command/
    │   └── MainCommand.java           # /ce help|list|gui|enchant|reload + Tab补全
    ├── listener/
    │   ├── CombatListener.java        # EntityDamageByEntityEvent(MELEE), HIGH优先
    │   ├── ToolListener.java          # BlockBreakEvent + Telepathy + ExperienceHarvest(矿)
    │   ├── ProjectileListener.java    # ProjectileHitEvent(主副手弓), HIGH优先
    │   ├── PlayerListener.java        # MoveEvent + DeathEvent(Soulbound) + DamageEvent(Void)
    │   ├── DeathListener.java         # EntityDeathEvent → ExperienceHarvest(杀)
    │   └── GUIListener.java           # Click/Drag保护 → Set<String>动态标题
    └── util/
        ├── EffectManager.java         # 粒子/音效, 受config开关控制
        └── ItemBuilder.java           # ItemStack链式构造器
```

## 核心设计决策

### 为什么不注册 Bukkit Enchantment？
1.12.2 无 NamespacedKey, 只能通过 `Enchantment.registerEnchantment()` 用整数 ID, 极易和原版/其他插件冲突。改为 **Lore 文本识别**:
- Lore 行格式: `§7中文名 罗马数字` (如 `§7雷霆 III`)
- 正则: `Pattern.compile("§7(.+) ([IVXL]+)$")`
- 反向查找: `enchantsByDisplayName` HashMap → O(1) 从名称取附魔对象

### 发光效果实现
Bukkit 物品必须至少有一个可见附魔才会发光, 所以:
1. 添加隐性 `DURABILITY I` (不允许 enforce=false, 强制可见)
2. 添加 `ItemFlag.HIDE_ENCHANTS` 隐藏 "耐久 I" 文字
3. 结果: 只见紫光, 不见文字

### 标记 (Marker) 附魔模式
某些附魔需调用事件特有 API (如 BlockBreakEvent 的 getDrops/setDropItems/Exp), 在 onTrigger() 内做不了。解决办法: onTrigger() 空实现, Listener 直接用 `getLevel()` 判断后处理。

| 附魔 | Listener | 关键 API |
|------|----------|---------|
| Telepathy | ToolListener | `getDrops(tool) → addItem() → 超额掉落` |
| Soulbound | PlayerListener#onPlayerDeath | `event.getDrops().removeIf()` |
| VoidWalker | PlayerListener#onPlayerDamage | 遍历 armor[], `event.setCancelled(true)`, 传送 |
| ExperienceHarvest | ToolListener + DeathListener | 矿: `event.setExpToDrop(+)`, 杀: `event.setDroppedExp(+)` |
| Magnetic | CustomEnchantsPlugin#BukkitRunnable | `getNearbyEntities(r,r,r) → Item.teleport()` |

## 触发 → 监听器 → 事件映射

| Trigger | Listener | Event | Priority | 备注 |
|----------|----------|-------|----------|------|
| MELEE_ATTACK | CombatListener | EntityDamageByEntityEvent | HIGH | only damager=Player |
| PROJECTILE_HIT | ProjectileListener | ProjectileHitEvent | HIGH | 主副手都查弓 |
| BLOCK_BREAK | ToolListener | BlockBreakEvent | HIGH | 后处理Telepathy+XP |
| PLAYER_WALK | PlayerListener#onPlayerMove | PlayerMoveEvent | NORMAL | 只查靴子 |
| PLAYER_HURT | PlayerListener#onPlayerDamage | EntityDamageEvent | HIGHEST | only VOID cause |
| PLAYER_DEATH | PlayerListener#onPlayerDeath | PlayerDeathEvent | HIGHEST | Soulbound保留 |
| ARMOR_HURT | (未实现) | — | — | 预留, 暂无附魔使用 |

### 共用派发循环
```java
enchants = getEnchantsOnItem(道具);
for (entry : enchants) {
    if (trigger不匹配) continue;
    if (冷却中) continue;
    if (Math.random() > enchant.getProcChance()) continue;
    enchant.onTrigger(player, target, item, level, event);
    enchantmentManager.setCooldown(playerId, enchant);
}
```

## 冷却系统

`ConcurrentHashMap<UUID, Map<String, Long>>` 双重嵌套:
- `isOnCooldown(id, enchant)` → `expiry > now()`
- `setCooldown(id, enchant)` → `expiry = now() + cooldown*1000`
- `removePlayerCooldowns(id)` → 玩家退出时清除, 防泄漏

**已知限制**: 监听器使用 `enchant.getCooldown()` (代码硬编码值), 未读取 ConfigManager 的 config.yml 覆盖值。如需配置覆盖冷却/概率, 需在监听器循环中改用 `configManager` 读取。

## CombatListener 触发顺序 (影响 damage 结果)

注册顺序决定循环顺序:
```
LightningStrike → LifeSteal → Venomous → ChainLightning → CriticalStrike → ShadowStrike
```

`CriticalStrike.setDamage(damage * multiplier)` 修改的是**护甲前**原始伤害, 所有后续附魔看到的是加倍后的值。`LifeSteal` 先于 CriticalStrike 执行, 它用 `getFinalDamage()` (护甲后实际伤害), 只影响吸血量不影响伤害链。

## 1.12.2 API 陷阱

| 陷阱 | 1.12.2 正确做法 | 错误示例 |
|------|----------------|---------|
| 爆炸 | `createExplosion(x, y, z, power, fire, breaks)` | `createExplosion(loc, power, fire, breaks)` 不存在 |
| 石英矿 | `Material.QUARTZ_ORE` | `NETHER_QUARTZ_ORE` (1.13+) |
| 静止水 | `Material.STATIONARY_WATER` | `Material.WATER` 不够, 需同时检查两种水 |
| addItem 超额 | 返回 `HashMap<Integer, ItemStack>` | 忽略返回值 → 多出来的物品被吞 |
| 护甲伤害值 | `event.getDamage()` 是护甲前, `getFinalDamage()` 是护甲后 | 混淆两者导致伤害计算错误 |
| 1.12.2 无 NamespacedKey | 别写 `new NamespacedKey(...)` | 编译报错 |
| getDrops 需工具 | `block.getDrops(tool)` 带附魔计算 | `block.getDrops()` 不加工具→无时运效果 |
| 床位置 | `player.getBedSpawnLocation()` | `player.getBedLocation()` (1.13+) |
| Sound 枚举 | `Sound.ENTITY_ENDERMEN_TELEPORT` | 1.12.2 Sound 枚举值可能不同于其他版本 |
| `--nogui` 不支持 | `--nojline` 替代 (输入不缓冲) | `--nogui` → 报错, 1.12.2 Paper 不认识 |

## 添加新附魔

### 主动型 (触发系统自动派发)
```java
public class NewEnchant extends CustomEnchantment {

    public NewEnchant() {
        super("new_id", "新附魔", 3,  // id(纯英文小写), 显示名, 最大等级
              EnchantmentRarity.RARE,
              EnchantmentTrigger.MELEE_ATTACK,  // 选现有Trigger
              0.20, 5);  // 默认概率, 默认冷却秒
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        if (target == null) return;
        // Cast event 到对应类型(可选防御型判断):
        if (!(event instanceof EntityDamageByEntityEvent)) return;

        // 你的效果
        target.getWorld().strikeLightningEffect(target.getLocation());
    }
}
```
然后在 `EnchantmentManager.registerAll()` 中加 `register(new NewEnchant())`, 在 `config.yml` `enchantments:` 下加配置段。

### 标记型 (效果在 Listener 中实现)
```java
public class NewMarker extends CustomEnchantment {
    public NewMarker() {
        super("new_marker", "标记附魔", 1,
              EnchantmentRarity.LEGENDARY, EnchantmentTrigger.PLAYER_DEATH,
              1.0, 0);
    }
    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        // 空实现 — 效果在 Listener 中
    }
}
```
在对应 Listener 中:
```java
CustomEnchantment enc = enchantmentManager.getById("new_marker");
for (ItemStack item : event.getDrops()) {
    int level = enchantmentManager.getLevel(item, enc);
    if (level > 0) { /* 你的特殊逻辑 */ }
}
```

### 全新触发条件
1. `EnchantmentTrigger` 加枚举
2. 新建/扩充 Listener
3. `CustomEnchantsPlugin.onEnable()` 注册 Listener
4. 在 Listener 中写触发派发循环 (抄现有 Listener 模板)

### config.yml 配置段
```yaml
  new_id:
    enabled: true          # 可禁用
    name: "新附魔"         # 显示名 (可覆盖代码名)
    max_level: 3
    proc_chance: 0.20      # 0.0~1.0
    cooldown: 5            # 秒, 0=无冷却
    description: "效果说明文字"
    applicable_items:      # 仅供文档/GUI, 代码不校验
      - DIAMOND_SWORD
      - IRON_SWORD
```

## 修改现有附魔

**改参数 (平衡性)**: 编辑 `config.yml` `enchantments.<id>` → `/ce reload` → 即时生效 (GUI标题也会更新)
**改代码逻辑**: 改对应 enchantment 类 → `mvn clean package` → 重放 jar → 重启服务器
**改触发条件**: 修改 `EnchantmentTrigger` 枚举值 + 对应 Listener 事件处理

## 编码规则

1. 所有用户可见消息从 config.yml 读取, 禁止硬编码显示文本
2. Lore 格式严格: `§7<span>中文名</span> 罗马数字` (§7 = 灰色)
3. 发光 = DURABILITY I(强制可见) + HIDE_ENCHANTS, 缺一不可
4. Listener 统一处理冷却/概率, onTrigger 只做效果逻辑
5. 标记附魔: onTrigger 空实现, Listener 用 `getLevel()/hasEnchant()` 直接判断
6. 多事件源附魔: 用多个 Listener 分别处理, 保持单向依赖
7. 定时任务 (Magnetic): `BukkitRunnable.runTaskTimer()`, 在 CustomEnchantsPlugin 注册
8. 新 Listener: 构造函数注入 EnchantmentManager, 在 CustomEnchantsPlugin 注册到 PluginManager

## 常见 Bug 及修复记录

1. **Telepathy 不掉落** — `setDropItems(false)` 会吞掉落, 必须手动 `getDrops(tool) → addItem()` 再处理超额
2. **GUI 标题不匹配** — 不能字符串常量比较, 用 `Set<String>` 动态匹配, `/ce reload` 时更新
3. **冷却内存泄漏** — PlayerQuitEvent 必须调 `removePlayerCooldowns()`
4. **ShadowStrike 卡墙** — 传送前检查落点: 方块透明度、液体、y<1, 三条件任意不满足则放弃
5. **PlayerMoveEvent 狂触发** — 旋转也会触发, 必须检查 `from.getBlockX/Z == to.getBlockX/Z`
6. **ProjectileListener 副手取弓失败** — 主手 null 时没查副手, 弓可能在副手
7. **CriticalStrike 影响后续附魔** — `setDamage(multiplied)` 是护甲前值, LifeSteal 因此排在它前面执行
8. **FrozenStep 触发太频繁** — 无冷却 → 加了 CD 1s 防止每 tick 都改方块

## 测试

```bash
# 部署
cp target/CustomEnchants-1.0.0.jar "E:/mc-server/1.12.2test/plugins/"

# 启动 (非交互模式)
cd "E:/mc-server/1.12.2test" && java -jar paper-1.12.2-mcres.cn.jar --nojline

# 控制台测试 (无玩家权限要求)
ce list          # 列出所有附魔
ce help          # 帮助

# 进游戏后测试
/ce gui                      # 打开 GUI
/ce enchant lightning_strike 3  # 给手持品附雷霆III
# 拿附魔剑打怪 → 观察触发
# 穿虚空行者靴子跳虚空 → 观察传送
# 挖矿 → 观察经验收割/末影背包
# 死亡 → 观察灵魂绑定是否保留
```
