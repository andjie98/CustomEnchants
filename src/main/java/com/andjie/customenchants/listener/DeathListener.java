package com.andjie.customenchants.listener;

import com.andjie.customenchants.enchant.EnchantmentManager;
import com.andjie.customenchants.enchant.enchantments.ExperienceHarvest;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

/**
 * 死亡监听器 — 处理击杀生物触发的附魔效果。
 * 当前处理: 经验收割（额外掉落经验）
 */
public class DeathListener implements Listener {

    private final EnchantmentManager enchantmentManager;

    public DeathListener(EnchantmentManager enchantmentManager) {
        this.enchantmentManager = enchantmentManager;
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        ItemStack weapon = killer.getInventory().getItemInMainHand();
        if (weapon == null || !weapon.hasItemMeta()) return;

        // 经验收割 — 额外经验
        int level = enchantmentManager.getLevel(weapon,
                enchantmentManager.getById("experience_harvest"));
        if (level > 0) {
            int bonus = ExperienceHarvest.getBonusXp(level);
            event.setDroppedExp(event.getDroppedExp() + bonus);

            // 经验粒子特效
            killer.getWorld().spawnParticle(Particle.VILLAGER_HAPPY,
                    event.getEntity().getLocation().add(0, 1, 0),
                    10, 0.5, 0.5, 0.5, 0.05);
        }
    }
}
