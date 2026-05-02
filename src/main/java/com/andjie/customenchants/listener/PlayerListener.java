package com.andjie.customenchants.listener;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.enchant.EnchantmentManager;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/**
 * 玩家监听器 — 处理移动、死亡、虚空伤害等触发的附魔效果。
 * 对应 EnchantmentTrigger.PLAYER_WALK、PLAYER_DEATH、PLAYER_HURT。
 */
public class PlayerListener implements Listener {

    private final EnchantmentManager enchantmentManager;

    public PlayerListener(EnchantmentManager enchantmentManager) {
        this.enchantmentManager = enchantmentManager;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        ItemStack boots = player.getInventory().getBoots();

        if (boots == null || !boots.hasItemMeta()) return;

        Map<CustomEnchantment, Integer> enchants = enchantmentManager.getEnchantsOnItem(boots);
        for (Map.Entry<CustomEnchantment, Integer> entry : enchants.entrySet()) {
            CustomEnchantment enchant = entry.getKey();
            int level = entry.getValue();

            if (enchant.getTrigger() != com.andjie.customenchants.api.EnchantmentTrigger.PLAYER_WALK) continue;
            if (enchantmentManager.isOnCooldown(player.getUniqueId(), enchant)) continue;
            if (Math.random() > enchant.getProcChance()) continue;

            enchant.onTrigger(player, null, boots, level, event);
            enchantmentManager.setCooldown(player.getUniqueId(), enchant);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        event.getDrops().removeIf(item -> hasSoulbound(item));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.VOID) return;

        Player player = (Player) event.getEntity();

        // 检查护甲是否有虚空行者附魔
        for (ItemStack armor : player.getInventory().getArmorContents()) {
            if (armor == null || !armor.hasItemMeta()) continue;

            int level = enchantmentManager.getLevel(armor,
                    enchantmentManager.getById("void_walker"));
            if (level > 0 && !enchantmentManager.isOnCooldown(player.getUniqueId(),
                    enchantmentManager.getById("void_walker"))) {

                // 取消虚空伤害并传送
                event.setCancelled(true);
                event.setDamage(0);

                Location safe = player.getBedSpawnLocation();
                if (safe == null || safe.getWorld() == null) {
                    safe = player.getWorld().getSpawnLocation();
                }

                player.teleport(safe);
                player.setFallDistance(0);
                player.setNoDamageTicks(60);

                player.sendMessage("§b✦ 虚空行者将你传送回了安全位置！");

                player.getWorld().playSound(player.getLocation(),
                        Sound.ENTITY_ENDERMEN_TELEPORT, 1.0f, 1.0f);
                player.getWorld().spawnParticle(Particle.DRAGON_BREATH,
                        player.getLocation(), 30, 1, 1, 1, 0.1);

                enchantmentManager.setCooldown(player.getUniqueId(),
                        enchantmentManager.getById("void_walker"));
                return;
            }
        }
    }

    private boolean hasSoulbound(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        CustomEnchantment soulbound = enchantmentManager.getById("soulbound");
        return soulbound != null && enchantmentManager.hasEnchant(item, soulbound);
    }
}
