package com.andjie.customenchants.enchant.enchantments;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.api.EnchantmentTrigger;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;

/**
 * 经验收割 — 击杀生物和挖掘矿石时获得额外经验。
 * 1/2/3级分别增加 5/15/30 额外经验。
 * 效果由 DeathListener（击杀）和 ToolListener（挖矿）直接处理。
 */
public class ExperienceHarvest extends CustomEnchantment {

    public ExperienceHarvest() {
        super("experience_harvest", "经验收割", 3,
              EnchantmentRarity.UNCOMMON, EnchantmentTrigger.BLOCK_BREAK,
              1.0, 0);
    }

    @Override
    public void onTrigger(Player player, LivingEntity target, ItemStack item, int level, Event event) {
        // 标记类附魔，具体实现在 ToolListener 和 DeathListener 中
    }

    /** 根据等级获取额外经验值 */
    public static int getBonusXp(int level) {
        switch (level) {
            case 1: return 5;
            case 2: return 15;
            case 3: return 30;
            default: return 5;
        }
    }
}
