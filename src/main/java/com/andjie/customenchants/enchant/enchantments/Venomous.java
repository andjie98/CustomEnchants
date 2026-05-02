package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * 剧毒 — 攻击附加中毒效果。
 * 每级延长中毒持续时间：1级3秒，2级5秒，3级7秒。
 * 效果等级固定为I级（不让中毒太强，靠持续时间平衡）。
 */
public class Venomous extends CustomEnchantment {

    private static final int[] DURATIONS = {60, 100, 140}; // tick数 (20 tick = 1秒)

    public Venomous() {
        super("venomous", "剧毒", 3,
              EnchantmentRarity.UNCOMMON, EnchantmentTrigger.MELEE_ATTACK,
              0.18, 2);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        if (!(event instanceof EntityDamageByEntityEvent)) return;
        if (target == null) return;

        int duration = DURATIONS[Math.min(level - 1, DURATIONS.length - 1)];
        target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, duration, 0));
    }
}
