package com.andjie.customenchants.api;

import org.bukkit.ChatColor;

/**
 * 附魔稀有度 — 影响 GUI 中显示的颜色。
 */
public enum EnchantmentRarity {

    COMMON(ChatColor.WHITE, "普通"),
    UNCOMMON(ChatColor.GREEN, "稀有"),
    RARE(ChatColor.AQUA, "史诗"),
    LEGENDARY(ChatColor.GOLD, "传说");

    private final ChatColor color;
    private final String displayName;

    EnchantmentRarity(ChatColor color, String displayName) {
        this.color = color;
        this.displayName = displayName;
    }

    public ChatColor getColor() { return color; }
    public String getDisplayName() { return displayName; }

    public String formatName(String enchantName) {
        return color + enchantName;
    }
}
