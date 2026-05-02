package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * 链式闪电 — 攻击时闪电链弹射到附近多个敌人。
 * 每级增加弹射目标数: 3 → 5 → 7，每个目标 4 点伤害。
 */
public class ChainLightning extends CustomEnchantment {

    public ChainLightning() {
        super("chain_lightning", "链式闪电", 3,
              EnchantmentRarity.RARE, EnchantmentTrigger.MELEE_ATTACK,
              0.20, 2);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        if (!(event instanceof EntityDamageByEntityEvent)) return;
        if (target == null || target.isDead()) return;

        int chainCount = 2 * level + 1; // 3→5→7
        double damage = 4.0;

        List<Entity> nearby = target.getNearbyEntities(6, 3, 6);
        int chained = 0;

        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_LIGHTNING_THUNDER, 0.5f, 1.5f);

        for (Entity e : nearby) {
            if (chained >= chainCount) break;
            if (e == player || e == target) continue;

            if (e instanceof LivingEntity && !e.isDead()) {
                LivingEntity le = (LivingEntity) e;

                // 粒子闪电效果
                le.getWorld().spawnParticle(Particle.CRIT_MAGIC,
                        le.getLocation().add(0, 1, 0), 15, 0.5, 0.5, 0.5, 0.3);
                le.getWorld().strikeLightningEffect(le.getLocation());

                // 造成伤害
                le.damage(damage, player);
                chained++;
            }
        }
    }
}
