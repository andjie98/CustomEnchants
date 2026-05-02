package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

/**
 * 末影背包 — 挖掘方块时掉落物直接进入背包。
 * 免去捡拾步骤，方便大量采集。
 */
public class Telepathy extends CustomEnchantment {

    public Telepathy() {
        super("telepathy", "末影背包", 1,
              EnchantmentRarity.LEGENDARY, EnchantmentTrigger.BLOCK_BREAK,
              1.0, 0);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        if (!(event instanceof BlockBreakEvent)) return;
        BlockBreakEvent breakEvent = (BlockBreakEvent) event;

        // 如果开启了 dropItems，我们在监听器中处理自动拾取
        // 这里不取消事件，由 ToolListener 做实际处理
    }
}
