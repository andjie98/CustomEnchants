package com.andjie.customenchants.api;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;

/**
 * 自定义附魔抽象基类。
 * 所有自定义附魔都继承此类并实现 onTrigger 方法。
 */
public abstract class CustomEnchantment {

    private final String id;
    private final String displayName;
    private final int maxLevel;
    private final EnchantmentRarity rarity;
    private final EnchantmentTrigger trigger;
    private final double procChance;
    private final int cooldown;

    protected CustomEnchantment(String id, String displayName, int maxLevel,
                                EnchantmentRarity rarity, EnchantmentTrigger trigger,
                                double procChance, int cooldown) {
        this.id = id;
        this.displayName = displayName;
        this.maxLevel = maxLevel;
        this.rarity = rarity;
        this.trigger = trigger;
        this.procChance = procChance;
        this.cooldown = cooldown;
    }

    /**
     * 触发附魔效果。
     *
     * @param player 触发附魔的玩家
     * @param target 目标实体（可能为 null，例如挖掘方块时）
     * @param item   触发附魔的物品
     * @param level  附魔等级
     * @param event  原始事件对象
     */
    public abstract void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event);

    // ---- getters ----

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public int getMaxLevel() { return maxLevel; }
    public EnchantmentRarity getRarity() { return rarity; }
    public EnchantmentTrigger getTrigger() { return trigger; }
    public double getProcChance() { return procChance; }
    public int getCooldown() { return cooldown; }

    public String getLoreLine(int level) {
        return "&7" + displayName + " " + toRoman(level);
    }

    private static String toRoman(int n) {
        switch (n) {
            case 1: return "I";
            case 2: return "II";
            case 3: return "III";
            case 4: return "IV";
            case 5: return "V";
            default: return String.valueOf(n);
        }
    }

    @Override
    public String toString() {
        return "CustomEnchantment{" + id + " (" + displayName + "), max=" + maxLevel + "}";
    }
}
