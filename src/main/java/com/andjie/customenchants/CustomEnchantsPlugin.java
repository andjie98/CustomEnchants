package com.andjie.customenchants;

import com.andjie.customenchants.command.MainCommand;
import com.andjie.customenchants.config.ConfigManager;
import com.andjie.customenchants.enchant.EnchantmentManager;
import com.andjie.customenchants.gui.EnchantGUI;
import com.andjie.customenchants.enchant.enchantments.MagneticAura;
import com.andjie.customenchants.listener.*;
import com.andjie.customenchants.util.EffectManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * CustomEnchants 主类 — 插件入口。
 *
 * 流程: onEnable() → 初始化管理器 → 注册附魔 → 注册监听器/命令
 */
public class CustomEnchantsPlugin extends JavaPlugin implements Listener {

    private EnchantmentManager enchantmentManager;
    private ConfigManager configManager;
    private EffectManager effectManager;
    private EnchantGUI gui;
    private GUIListener guiListener;

    @Override
    public void onEnable() {
        long start = System.currentTimeMillis();

        // 1. 初始化配置
        this.configManager = new ConfigManager(this);
        getLogger().info("配置文件加载完成");

        // 2. 初始化特效管理器
        this.effectManager = new EffectManager(this);

        // 3. 初始化附魔管理器并注册所有附魔
        this.enchantmentManager = new EnchantmentManager(this);
        enchantmentManager.registerAll();

        // 4. 初始化 GUI
        this.gui = new EnchantGUI(enchantmentManager, configManager);

        // 5. 初始化 GUI 保护监听器
        this.guiListener = new GUIListener();
        guiListener.addProtectedTitle(ChatColor.translateAlternateColorCodes('&',
                configManager.getGuiTitle()));

        // 6. 注册监听器
        getServer().getPluginManager().registerEvents(new CombatListener(enchantmentManager), this);
        getServer().getPluginManager().registerEvents(new ToolListener(enchantmentManager), this);
        getServer().getPluginManager().registerEvents(new ProjectileListener(enchantmentManager), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(enchantmentManager), this);
        getServer().getPluginManager().registerEvents(guiListener, this);
        getServer().getPluginManager().registerEvents(new DeathListener(enchantmentManager), this);
        getServer().getPluginManager().registerEvents(this, this); // PlayerQuitEvent

        // 7. 启动磁性附魔定时任务 (每秒检测)
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    ItemStack boots = player.getInventory().getBoots();
                    if (boots == null || !boots.hasItemMeta()) continue;

                    int level = enchantmentManager.getLevel(boots,
                            enchantmentManager.getById("magnetic"));
                    if (level <= 0) continue;

                    int radius = MagneticAura.getRadius(level);
                    for (Entity entity : player.getNearbyEntities(radius, radius, radius)) {
                        if (entity instanceof Item && !entity.isDead()) {
                            entity.teleport(player.getLocation().add(0, 0.5, 0));
                        }
                    }
                }
            }
        }.runTaskTimer(this, 0L, 20L);

        // 8. 注册命令
        MainCommand mainCmd = new MainCommand(enchantmentManager, configManager, gui, guiListener);
        getCommand("customenchant").setExecutor(mainCmd);
        getCommand("customenchant").setTabCompleter(mainCmd);

        long elapsed = System.currentTimeMillis() - start;
        getLogger().info("✔ CustomEnchants 已启用 (" + elapsed + "ms)");
    }

    @Override
    public void onDisable() {
        getLogger().info("CustomEnchants 已禁用");
    }

    /** 清理玩家冷却数据，防止内存泄漏 */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        enchantmentManager.removePlayerCooldowns(event.getPlayer().getUniqueId());
    }

    // ---- 获取单例 ----

    public EnchantmentManager getEnchantmentManager() { return enchantmentManager; }
    public ConfigManager getConfigManager() { return configManager; }
    public EffectManager getEffectManager() { return effectManager; }
    public GUIListener getGuiListener() { return guiListener; }
}
