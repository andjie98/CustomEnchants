package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

/**
 * 影袭 — 攻击时传送至目标背后并造成额外 6 点伤害。
 * 高冷却（8秒），盗贼系附魔。
 */
public class ShadowStrike extends CustomEnchantment {

    public ShadowStrike() {
        super("shadow_strike", "影袭", 1,
              EnchantmentRarity.LEGENDARY, EnchantmentTrigger.MELEE_ATTACK,
              0.25, 8);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        if (!(event instanceof EntityDamageByEntityEvent)) return;
        if (target == null) return;

        // 计算目标背后位置
        Location targetLoc = target.getLocation();
        Vector direction = targetLoc.getDirection().normalize();
        Location behind = targetLoc.clone().add(direction.clone().multiply(-2));
        behind.setYaw(targetLoc.getYaw());
        behind.setPitch(targetLoc.getPitch());

        // 确保落点安全（避免岩浆、虚空、方块内）
        Block landingBlock = behind.getBlock();
        Block aboveBlock = behind.clone().add(0, 1, 0).getBlock();
        if (!landingBlock.getType().isTransparent() || landingBlock.isLiquid()) {
            behind.setY(behind.getY() + 1);
        }
        if (!aboveBlock.getType().isTransparent()) {
            behind.setY(behind.getY() - 1);
        }
        // 如果还是不安全则放弃传送
        if (!behind.getBlock().getType().isTransparent()
                || behind.getBlock().isLiquid()
                || behind.getY() < 1) {
            return;
        }

        // 传送
        player.teleport(behind);

        // 额外伤害
        EntityDamageByEntityEvent dEvent = (EntityDamageByEntityEvent) event;
        dEvent.setDamage(dEvent.getDamage() + 6.0);

        // 特效
        target.getWorld().playSound(target.getLocation(), Sound.ENTITY_ENDERMEN_TELEPORT, 1.0f, 1.2f);
        target.getWorld().spawnParticle(Particle.PORTAL, target.getLocation(), 40, 1, 1, 1, 0.2);
        player.getWorld().spawnParticle(Particle.SMOKE_LARGE, behind, 15, 0.5, 0.5, 0.5, 0.05);
    }
}
