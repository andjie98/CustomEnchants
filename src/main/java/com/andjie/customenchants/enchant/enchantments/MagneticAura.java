package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;

/**
 * 磁性 — 自动吸引附近掉落物到身边。
 * 范围: 1级 3 格, 2级 5 格, 3级 7 格。
 * 效果由插件主类中的 BukkitRunnable 定时任务执行。
 */
public class MagneticAura extends CustomEnchantment {

    public MagneticAura() {
        super("magnetic", "磁性", 3,
              EnchantmentRarity.UNCOMMON, EnchantmentTrigger.PLAYER_WALK,
              1.0, 0);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        // 标记类附魔，具体实现在主类 BukkitRunnable 中
    }

    /** 根据等级获取吸引半径 */
    public static int getRadius(int level) {
        return 2 * level + 1; // 3→5→7
    }
}
