package com.andjie.customenchants.listener;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.enchant.EnchantmentManager;
import com.andjie.customenchants.enchant.enchantments.ExperienceHarvest;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/**
 * 工具监听器 — 处理挖掘方块触发的附魔效果。
 * 对应 EnchantmentTrigger.BLOCK_BREAK，以及经验收割/末影背包特殊处理。
 */
public class ToolListener implements Listener {

    private final EnchantmentManager enchantmentManager;

    private static final Material[] ORES = {
            Material.DIAMOND_ORE, Material.EMERALD_ORE,
            Material.GOLD_ORE, Material.IRON_ORE,
            Material.COAL_ORE, Material.LAPIS_ORE,
            Material.REDSTONE_ORE, Material.GLOWING_REDSTONE_ORE,
            Material.QUARTZ_ORE
    };

    public ToolListener(EnchantmentManager enchantmentManager) {
        this.enchantmentManager = enchantmentManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();

        if (tool == null || !tool.hasItemMeta()) return;

        // 先处理通过触发系统的附魔
        Map<CustomEnchantment, Integer> enchants = enchantmentManager.getEnchantsOnItem(tool);
        for (Map.Entry<CustomEnchantment, Integer> entry : enchants.entrySet()) {
            CustomEnchantment enchant = entry.getKey();
            int level = entry.getValue();

            if (enchant.getTrigger() != com.andjie.customenchants.api.EnchantmentTrigger.BLOCK_BREAK) continue;
            if (enchantmentManager.isOnCooldown(player.getUniqueId(), enchant)) continue;
            if (Math.random() > enchant.getProcChance()) continue;

            enchant.onTrigger(player, null, tool, level, event);
            enchantmentManager.setCooldown(player.getUniqueId(), enchant);
        }

        // 末影背包 — 掉落物直接进背包
        if (event.isDropItems() && hasEnchantOnItem(tool, "telepathy")) {
            event.setDropItems(false);
            for (ItemStack drop : event.getBlock().getDrops(tool)) {
                if (drop != null && drop.getType() != Material.AIR) {
                    player.getInventory().addItem(drop)
                            .values().forEach(excess ->
                                player.getWorld().dropItemNaturally(
                                        event.getBlock().getLocation().add(0.5, 0.5, 0.5), excess));
                }
            }
        }

        // 经验收割 — 矿物额外经验
        if (isOre(event.getBlock().getType())) {
            int harvestLevel = enchantmentManager.getLevel(tool,
                    enchantmentManager.getById("experience_harvest"));
            if (harvestLevel > 0) {
                int bonus = ExperienceHarvest.getBonusXp(harvestLevel);
                event.setExpToDrop(event.getExpToDrop() + bonus);

                player.getWorld().spawnParticle(Particle.VILLAGER_HAPPY,
                        event.getBlock().getLocation().add(0.5, 1, 0.5),
                        8, 0.3, 0.3, 0.3, 0.05);
            }
        }
    }

    private boolean hasEnchantOnItem(ItemStack item, String id) {
        CustomEnchantment enchant = enchantmentManager.getById(id);
        return enchant != null && enchantmentManager.hasEnchant(item, enchant);
    }

    private boolean isOre(Material material) {
        for (Material ore : ORES) {
            if (ore == material) return true;
        }
        return false;
    }
}
