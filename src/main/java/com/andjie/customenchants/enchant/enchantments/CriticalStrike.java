package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

/**
 * 毁灭性打击 — 概率造成多倍伤害。
 * 1级 1.5x, 2级 2.0x, 3级 2.5x。
 * 触发时带暴击粒子特效。
 */
public class CriticalStrike extends CustomEnchantment {

    public CriticalStrike() {
        super("critical_strike", "毁灭性打击", 3,
              EnchantmentRarity.RARE, EnchantmentTrigger.MELEE_ATTACK,
              0.15, 0);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        if (!(event instanceof EntityDamageByEntityEvent)) return;
        if (target == null) return;

        EntityDamageByEntityEvent dEvent = (EntityDamageByEntityEvent) event;
        double multiplier = 1.0 + 0.5 * level; // 1.5→2.0→2.5
        dEvent.setDamage(dEvent.getDamage() * multiplier);

        // 暴击视觉反馈
        target.getWorld().spawnParticle(Particle.CRIT,
                target.getLocation().add(0, 1, 0), 30, 0.8, 0.8, 0.8, 0.5);
        target.getWorld().spawnParticle(Particle.SWEEP_ATTACK,
                target.getLocation().add(0, 1, 0), 1, 0, 0, 0, 0);
        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 1.0f);
    }
}
