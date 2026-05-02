package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;

/**
 * 虚空行者 — 掉入虚空时传送回安全位置（出生点/世界出生点）。
 * 标记类附魔，效果实现在 PlayerListener.onPlayerDamage() 中。
 */
public class VoidWalker extends CustomEnchantment {

    public VoidWalker() {
        super("void_walker", "虚空行者", 1,
              EnchantmentRarity.LEGENDARY, EnchantmentTrigger.PLAYER_HURT,
              1.0, 30);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        // 标记类附魔：效果由 PlayerListener.onPlayerDamage() 直接处理
    }
}
