package com.andjie.customenchants.listener;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.enchant.EnchantmentManager;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/**
 * 远程攻击监听器 — 处理弓箭射中目标时的附魔效果。
 * 对应 EnchantmentTrigger.PROJECTILE_HIT。
 */
public class ProjectileListener implements Listener {

    private final EnchantmentManager enchantmentManager;

    public ProjectileListener(EnchantmentManager enchantmentManager) {
        this.enchantmentManager = enchantmentManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player)) return;
        if (!(event.getHitEntity() instanceof LivingEntity) && event.getHitBlock() == null) return;

        Player player = (Player) event.getEntity().getShooter();
        ItemStack bow = player.getInventory().getItemInMainHand();

        // 可能弓在另一只手
        if (bow == null || !bow.hasItemMeta()) {
            bow = player.getInventory().getItemInOffHand();
        }
        if (bow == null || !bow.hasItemMeta()) return;

        Map<CustomEnchantment, Integer> enchants = enchantmentManager.getEnchantsOnItem(bow);
        for (Map.Entry<CustomEnchantment, Integer> entry : enchants.entrySet()) {
            CustomEnchantment enchant = entry.getKey();
            int level = entry.getValue();

            if (enchant.getTrigger() != com.andjie.customenchants.api.EnchantmentTrigger.PROJECTILE_HIT) continue;
            if (enchantmentManager.isOnCooldown(player.getUniqueId(), enchant)) continue;
            if (Math.random() > enchant.getProcChance()) continue;

            LivingEntity target = (event.getHitEntity() instanceof LivingEntity) ? (LivingEntity) event.getHitEntity() : null;
            enchant.onTrigger(player, target, bow, level, event);
            enchantmentManager.setCooldown(player.getUniqueId(), enchant);
        }
    }
}
