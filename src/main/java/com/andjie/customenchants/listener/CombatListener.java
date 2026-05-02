package com.andjie.customenchants.listener;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.enchant.EnchantmentManager;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

/**
 * 战斗监听器 — 处理近战攻击触发的附魔效果。
 * 对应 EnchantmentTrigger.MELEE_ATTACK。
 *
 * 附魔触发顺序 = 注册顺序（LightningStrike → LifeSteal → Venomous → ChainLightning
 * → CriticalStrike → ShadowStrike）。注意：CriticalStrike 会调用 event.setDamage()
 * 修改最终伤害，后续触发的附魔将看到修改后的值；LifeSteal 基于原始伤害吸血，
 * 先于 CriticalStrike 处理，不受影响。
 */
public class CombatListener implements Listener {

    private final EnchantmentManager enchantmentManager;

    public CombatListener(EnchantmentManager enchantmentManager) {
        this.enchantmentManager = enchantmentManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof LivingEntity)) return;

        Player player = (Player) event.getDamager();
        LivingEntity target = (LivingEntity) event.getEntity();
        ItemStack weapon = player.getInventory().getItemInMainHand();

        if (weapon == null || !weapon.hasItemMeta()) return;

        Map<CustomEnchantment, Integer> enchants = enchantmentManager.getEnchantsOnItem(weapon);
        for (Map.Entry<CustomEnchantment, Integer> entry : enchants.entrySet()) {
            CustomEnchantment enchant = entry.getKey();
            int level = entry.getValue();

            if (enchant.getTrigger() != com.andjie.customenchants.api.EnchantmentTrigger.MELEE_ATTACK) continue;

            // 冷却检查
            if (enchantmentManager.isOnCooldown(player.getUniqueId(), enchant)) continue;

            // 概率判定
            if (Math.random() > enchant.getProcChance()) continue;

            enchant.onTrigger(player, target, weapon, level, event);
            enchantmentManager.setCooldown(player.getUniqueId(), enchant);
        }
    }
}
