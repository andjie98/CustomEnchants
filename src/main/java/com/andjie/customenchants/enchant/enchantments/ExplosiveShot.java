package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;

/**
 * 爆破射击 — 箭矢命中时产生爆炸。
 * 1级爆炸威力2.0，2级威力3.5，不破坏地形。
 */
public class ExplosiveShot extends CustomEnchantment {

    public ExplosiveShot() {
        super("explosive_shot", "爆破射击", 2,
              EnchantmentRarity.RARE, EnchantmentTrigger.PROJECTILE_HIT,
              0.25, 3);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        if (!(event instanceof ProjectileHitEvent)) return;

        ProjectileHitEvent hitEvent = (ProjectileHitEvent) event;
        if (hitEvent.getEntity().getShooter() != player) return;

        float power = (level == 1) ? 2.0f : 3.5f;

        org.bukkit.Location loc = hitEvent.getEntity().getLocation();
        hitEvent.getEntity().getWorld().createExplosion(
                loc.getX(), loc.getY(), loc.getZ(),
                power,
                false,   // 不引燃
                false    // 不破坏方块
        );

        hitEvent.getEntity().getWorld().playSound(
                hitEvent.getEntity().getLocation(),
                Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 1.0f
        );
    }
}
