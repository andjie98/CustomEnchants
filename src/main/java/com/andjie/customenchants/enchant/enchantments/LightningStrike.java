package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

/**
 * 雷霆 — 攻击时有概率召唤闪电劈中目标。
 * 等级越高，闪电数量越多（最高3道）。
 */
public class LightningStrike extends CustomEnchantment {

    public LightningStrike() {
        super("lightning_strike", "雷霆", 3,
              EnchantmentRarity.RARE, EnchantmentTrigger.MELEE_ATTACK,
              0.12, 5);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        if (!(event instanceof EntityDamageByEntityEvent)) return;
        if (target == null) return;

        Location loc = target.getLocation();
        int strikes = Math.min(level, 3);

        for (int i = 0; i < strikes; i++) {
            // 每道闪电略微偏移位置，避免完全重叠
            Location strikeLoc = loc.clone().add(
                    (Math.random() - 0.5) * 2,
                    0,
                    (Math.random() - 0.5) * 2
            );
            target.getWorld().strikeLightning(strikeLoc);
        }

        target.getWorld().playSound(loc, Sound.ENTITY_LIGHTNING_THUNDER, 1.0f, 1.0f);
    }
}
