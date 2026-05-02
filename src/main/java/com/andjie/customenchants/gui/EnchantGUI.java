package com.andjie.customenchants.gui;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.api.EnchantmentRarity;
import com.andjie.customenchants.config.ConfigManager;
import com.andjie.customenchants.enchant.EnchantmentManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/**
 * 附魔列表 GUI — 以图形界面展示所有可用附魔及详情。
 */
public class EnchantGUI {

    private final EnchantmentManager enchantmentManager;
    private final ConfigManager configManager;

    public EnchantGUI(EnchantmentManager enchantmentManager, ConfigManager configManager) {
        this.enchantmentManager = enchantmentManager;
        this.configManager = configManager;
    }

    /** 打开附魔浏览 GUI */
    public void open(Player player) {
        int rows = configManager.getGuiRows();
        Inventory inv = Bukkit.createInventory(null, rows * 9,
                ChatColor.translateAlternateColorCodes('&', configManager.getGuiTitle()));

        // 填充边框
        ItemStack filler = createFillerItem();
        for (int i = 0; i < rows * 9; i++) {
            inv.setItem(i, filler);
        }

        // 放置附魔物品（从第2行第2列开始）
        int slot = 10;
        for (CustomEnchantment enchant : enchantmentManager.getAllEnabled()) {
            if (slot >= rows * 9 - 1) break;
            // 跳过边框列（每行第1列和第9列）
            if (slot % 9 == 0 || slot % 9 == 8) {
                slot++;
            }
            inv.setItem(slot, createEnchantDisplayItem(enchant));
            slot++;
        }

        player.openInventory(inv);
    }

    private ItemStack createEnchantDisplayItem(CustomEnchantment enchant) {
        Material material;
        switch (enchant.getRarity()) {
            case COMMON:    material = Material.ENCHANTED_BOOK; break;
            case UNCOMMON:  material = Material.BOOK; break;
            case RARE:      material = Material.DIAMOND_SWORD; break;
            case LEGENDARY: material = Material.NETHER_STAR; break;
            default:        material = Material.ENCHANTED_BOOK;
        }

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(enchant.getRarity().formatName(enchant.getDisplayName()));

        List<String> lore = new ArrayList<>();
        lore.add("");

        // 从配置读取描述
        String desc = configManager.getConfigString(
                "enchantments." + enchant.getId() + ".description", "暂无描述");
        lore.add(ChatColor.GRAY + "效果: " + ChatColor.WHITE + desc);
        lore.add("");

        // 属性信息
        lore.add(ChatColor.GRAY + "稀有度: " + enchant.getRarity().getColor() + enchant.getRarity().getDisplayName());
        lore.add(ChatColor.GRAY + "最大等级: " + ChatColor.WHITE + enchant.getMaxLevel());
        lore.add(ChatColor.GRAY + "触发概率: " + ChatColor.WHITE + Math.round(enchant.getProcChance() * 100) + "%");
        if (enchant.getCooldown() > 0) {
            lore.add(ChatColor.GRAY + "冷却时间: " + ChatColor.WHITE + enchant.getCooldown() + "秒");
        }
        lore.add("");

        lore.add(ChatColor.YELLOW + "拖动物品到此栏位来附魔");

        meta.setLore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
        item.setItemMeta(meta);

        return item;
    }

    private ItemStack createFillerItem() {
        Material mat = Material.STAINED_GLASS_PANE;
        ItemStack item = new ItemStack(mat, 1, (short) 15); // 15 = 黑色
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(" ");
        item.setItemMeta(meta);
        return item;
    }
}
