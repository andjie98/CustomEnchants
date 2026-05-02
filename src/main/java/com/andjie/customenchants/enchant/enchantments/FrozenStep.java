package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;

/**
 * 冰霜行者 — 走过水面时结冰。
 * 玩家移动经过的水面会暂时结冰，一段时间后自然融化。
 * 结冰半径随等级提升。
 */
public class FrozenStep extends CustomEnchantment {

    public FrozenStep() {
        super("frozen_step", "冰霜行者", 2,
              EnchantmentRarity.UNCOMMON, EnchantmentTrigger.PLAYER_WALK,
              1.0, 1);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        if (!(event instanceof PlayerMoveEvent)) return;
        PlayerMoveEvent moveEvent = (PlayerMoveEvent) event;

        // 只有位置实际改变时才触发，避免原地旋转一直触发
        if (moveEvent.getFrom().getBlockX() == moveEvent.getTo().getBlockX()
                && moveEvent.getFrom().getBlockZ() == moveEvent.getTo().getBlockZ()) {
            return;
        }

        int radius = level + 1;  // 1级半径2，2级半径3
        Location center = player.getLocation();

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                Location loc = center.clone().add(x, -1, z);
                Block block = loc.getBlock();
                Block above = loc.clone().add(0, 1, 0).getBlock();

                if (block.getType() == Material.WATER || block.getType() == Material.STATIONARY_WATER) {
                    if (above.getType() == Material.AIR) {
                        block.setType(Material.FROSTED_ICE);
                    }
                }
            }
        }
    }
}
