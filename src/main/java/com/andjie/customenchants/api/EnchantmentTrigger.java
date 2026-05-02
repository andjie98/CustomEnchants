package com.andjie.customenchants.api;

/**
 * 附魔触发条件枚举。
 * 定义了何时触发附魔效果，每个枚举值对应一种事件类型。
 */
public enum EnchantmentTrigger {

    /** 近战攻击实体 */
    MELEE_ATTACK,
    /** 弓箭/抛射物命中 */
    PROJECTILE_HIT,
    /** 挖掘方块 */
    BLOCK_BREAK,
    /** 玩家行走 / 移动 */
    PLAYER_WALK,
    /** 玩家受伤 */
    PLAYER_HURT,
    /** 玩家死亡 */
    PLAYER_DEATH,
    /** 护甲穿戴时受伤 */
    ARMOR_HURT,
}
