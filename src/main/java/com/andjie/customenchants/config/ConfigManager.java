package com.andjie.customenchants.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

/**
 * 配置管理器 — 从 config.yml 读取附魔参数并覆盖代码默认值。
 * 还提供消息、GUI 设置等读取方法。
 */
public class ConfigManager {

    private final JavaPlugin plugin;
    private final Map<String, EnchantConfig> configCache = new HashMap<>();

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
    }

    /** 重载配置文件 */
    public void reload() {
        plugin.reloadConfig();
        configCache.clear();
    }

    /** 获取附魔的配置覆盖值 */
    public EnchantConfig getEnchantConfig(String enchantId) {
        return configCache.computeIfAbsent(enchantId, id -> {
            ConfigurationSection sec = plugin.getConfig().getConfigurationSection("enchantments." + id);
            if (sec == null) return new EnchantConfig(true, 1.0, 0);
            return new EnchantConfig(
                    sec.getBoolean("enabled", true),
                    sec.getDouble("proc_chance", 1.0),
                    sec.getInt("cooldown", 0)
            );
        });
    }

    /** 读取消息 */
    public String getMessage(String key) {
        return plugin.getConfig().getString("messages." + key, "&c消息未配置: " + key);
    }

    /** 读取消息前缀 */
    public String getPrefix() {
        return plugin.getConfig().getString("messages.prefix", "&7[&b自定义附魔&7] ");
    }

    /** 读取 GUI 标题 */
    public String getGuiTitle() {
        return plugin.getConfig().getString("gui.title", "&8&l自定义附魔");
    }

    /** 读取 GUI 行数 */
    public int getGuiRows() {
        return plugin.getConfig().getInt("gui.rows", 3);
    }

    /** 判断粒子效果是否启用 */
    public boolean isParticlesEnabled() {
        return plugin.getConfig().getBoolean("particles.enabled", true);
    }

    /** 判断音效是否启用 */
    public boolean isSoundsEnabled() {
        return plugin.getConfig().getBoolean("sounds.enabled", true);
    }

    /** 获取指定附魔的冷却时间（配置覆盖） */
    public int getCooldown(String enchantId) {
        return getEnchantConfig(enchantId).cooldown;
    }

    /** 获取指定附魔的触发概率（配置覆盖） */
    public double getProcChance(String enchantId) {
        return getEnchantConfig(enchantId).procChance;
    }

    /** 读取任意路径的配置字符串 */
    public String getConfigString(String path, String def) {
        return plugin.getConfig().getString(path, def);
    }

    // ---- 内部配置值类 ----

    public static class EnchantConfig {
        public final boolean enabled;
        public final double procChance;
        public final int cooldown;

        public EnchantConfig(boolean enabled, double procChance, int cooldown) {
            this.enabled = enabled;
            this.procChance = procChance;
            this.cooldown = cooldown;
        }
    }
}
