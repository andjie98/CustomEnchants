package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

/**
 * 生命偷取 — 造成伤害时恢复生命值。
 * 每级恢复伤害值 * 5% 的生命（4级 = 20%）。
 * 不会超过被偷取者当前血量。
 */
public class LifeSteal extends CustomEnchantment {

    // 每级恢复百分比
    private static final double HEAL_PERCENT_PER_LEVEL = 0.05;

    public LifeSteal() {
        super("life_steal", "生命偷取", 4,
              EnchantmentRarity.UNCOMMON, EnchantmentTrigger.MELEE_ATTACK,
              0.20, 0);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        if (!(event instanceof EntityDamageByEntityEvent)) return;
        if (target == null) return;

        EntityDamageByEntityEvent damageEvent = (EntityDamageByEntityEvent) event;
        double damage = damageEvent.getFinalDamage();
        double healAmount = Math.min(damage * HEAL_PERCENT_PER_LEVEL * level, target.getHealth());

        double newHealth = Math.min(player.getHealth() + healAmount, player.getMaxHealth());
        player.setHealth(newHealth);
    }
}
