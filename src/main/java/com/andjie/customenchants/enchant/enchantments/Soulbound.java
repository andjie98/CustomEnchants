package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;

/**
 * 灵魂绑定 — 死亡时该物品不会掉落。
 * 持有该附魔的物品死亡后保留在背包中。
 * 效果完全由 PlayerListener 处理，这里只作为标记。
 */
public class Soulbound extends CustomEnchantment {

    public Soulbound() {
        super("soulbound", "灵魂绑定", 1,
              EnchantmentRarity.LEGENDARY, EnchantmentTrigger.PLAYER_DEATH,
              1.0, 0);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        // 处理逻辑在 PlayerListener 中
        // 此处仅作为标记类
    }
}
