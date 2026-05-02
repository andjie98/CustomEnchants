package com.andjie.customenchants.enchant;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.enchant.enchantments.*;
import org.bukkit.ChatColor;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 附魔管理器 — 管理自定义附魔的注册、检测和应用。
 *
 * 核心思路：不注册到 Bukkit Enchantment 表（避免 ID 冲突），
 * 而是通过物品 Lore 识别附魔+隐形耐久附魔产生发光效果。
 */
public class EnchantmentManager {

    private static final Pattern LORE_PATTERN = Pattern.compile("§7(.+) ([IVXL]+)$");

    private final JavaPlugin plugin;
    private final Map<String, CustomEnchantment> enchantsById = new LinkedHashMap<>();
    private final Map<String, CustomEnchantment> enchantsByDisplayName = new HashMap<>();
    private final Map<UUID, Map<String, Long>> cooldowns = new ConcurrentHashMap<>();

    public EnchantmentManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /** 注册所有自定义附魔 */
    public void registerAll() {
        register(new LightningStrike());
        register(new LifeSteal());
        register(new ExplosiveShot());
        register(new Telepathy());
        register(new FrozenStep());
        register(new Venomous());
        register(new Soulbound());
        register(new ChainLightning());
        register(new CriticalStrike());
        register(new ShadowStrike());
        register(new VoidWalker());
        register(new ExperienceHarvest());
        register(new MagneticAura());
        plugin.getLogger().info("已注册 " + enchantsById.size() + " 个自定义附魔");
    }

    private void register(CustomEnchantment enchant) {
        enchantsById.put(enchant.getId(), enchant);
        enchantsByDisplayName.put(enchant.getDisplayName(), enchant);
        plugin.getLogger().info("  ✓ " + enchant.getDisplayName()
                + " (" + enchant.getId() + ") 最大:" + enchant.getMaxLevel()
                + " 概率:" + Math.round(enchant.getProcChance() * 100) + "%");
    }

    // ---- 冷却 ----

    public boolean isOnCooldown(UUID playerId, CustomEnchantment enchant) {
        if (enchant.getCooldown() <= 0) return false;
        Map<String, Long> playerCooldowns = cooldowns.get(playerId);
        if (playerCooldowns == null) return false;
        Long expiry = playerCooldowns.get(enchant.getId());
        return expiry != null && System.currentTimeMillis() < expiry;
    }

    public void setCooldown(UUID playerId, CustomEnchantment enchant) {
        if (enchant.getCooldown() <= 0) return;
        long expiry = System.currentTimeMillis() + (enchant.getCooldown() * 1000L);
        cooldowns.computeIfAbsent(playerId, k -> new ConcurrentHashMap<>())
                .put(enchant.getId(), expiry);
    }

    /** 清理玩家冷却数据（玩家退出时调用，防止内存泄漏） */
    public void removePlayerCooldowns(UUID playerId) {
        cooldowns.remove(playerId);
    }

    // ---- 物品检测（基于 Lore） ----

    /**
     * 检测物品上指定附魔的等级。
     * 遍历物品 Lore，匹配 "§7附魔名 罗马数字" 格式的行。
     */
    public int getLevel(ItemStack item, CustomEnchantment enchant) {
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasLore()) return 0;

        for (String line : item.getItemMeta().getLore()) {
            Matcher m = LORE_PATTERN.matcher(line);
            if (m.matches() && m.group(1).equals(enchant.getDisplayName())) {
                return romanToInt(m.group(2));
            }
        }
        return 0;
    }

    public boolean hasEnchant(ItemStack item, CustomEnchantment enchant) {
        return getLevel(item, enchant) > 0;
    }

    /**
     * 扫描物品 Lore 返回所有自定义附魔及等级。
     * 通过反向显示名 Map 实现 O(N) 查找（N = lore 行数）。
     */
    public Map<CustomEnchantment, Integer> getEnchantsOnItem(ItemStack item) {
        Map<CustomEnchantment, Integer> result = new LinkedHashMap<>();
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasLore()) return result;

        for (String line : item.getItemMeta().getLore()) {
            Matcher m = LORE_PATTERN.matcher(line);
            if (!m.matches()) continue;

            CustomEnchantment enchant = enchantsByDisplayName.get(m.group(1));
            if (enchant != null) {
                result.put(enchant, romanToInt(m.group(2)));
            }
        }
        return result;
    }

    // ---- 附魔应用 ----

    /**
     * 为物品应用自定义附魔。
     * 1. 添加 Lore 显示行
     * 2. 添加隐形耐久附魔 → 产生发光效果
     * 3. 添加 HIDE_ENCHANTS Flag → 隐藏 "耐久 I" 文字
     */
    public ItemStack applyEnchant(ItemStack item, CustomEnchantment enchant, int level) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        // 添加 lore 行
        List<String> lore = meta.hasLore() ? meta.getLore() : new ArrayList<>();
        String loreLine = ChatColor.translateAlternateColorCodes('&', enchant.getLoreLine(level));

        // 避免重复添加同一附魔
        lore.removeIf(line -> {
            Matcher m = LORE_PATTERN.matcher(line);
            return m.matches() && m.group(1).equals(enchant.getDisplayName());
        });
        lore.add(0, loreLine);
        meta.setLore(lore);

        // 添加隐形耐久附魔 → 产生发光效果
        meta.addEnchant(Enchantment.DURABILITY, 1, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        item.setItemMeta(meta);
        return item;
    }

    // ---- 查询 ----

    public CustomEnchantment getById(String id) {
        return enchantsById.get(id.toLowerCase());
    }

    public Collection<CustomEnchantment> getAll() {
        return Collections.unmodifiableCollection(enchantsById.values());
    }

    public List<CustomEnchantment> getAllEnabled() {
        return enchantsById.values().stream()
                .filter(e -> plugin.getConfig()
                        .getBoolean("enchantments." + e.getId() + ".enabled", true))
                .collect(Collectors.toList());
    }

    // ---- 工具方法 ----

    private static int romanToInt(String roman) {
        switch (roman) {
            case "I":    return 1;
            case "II":   return 2;
            case "III":  return 3;
            case "IV":   return 4;
            case "V":    return 5;
            default:     return 1;
        }
    }
}
