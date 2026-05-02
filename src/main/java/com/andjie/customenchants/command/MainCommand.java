package com.andjie.customenchants.command;

import com.andjie.customenchants.api.CustomEnchantment;
import com.andjie.customenchants.config.ConfigManager;
import com.andjie.customenchants.enchant.EnchantmentManager;
import com.andjie.customenchants.gui.EnchantGUI;
import com.andjie.customenchants.listener.GUIListener;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * /customenchant (/ce) 主命令处理器。
 * 支持 help, list, gui, enchant, reload 子命令。
 */
public class MainCommand implements CommandExecutor, TabCompleter {

    private final EnchantmentManager enchantmentManager;
    private final ConfigManager configManager;
    private final EnchantGUI gui;
    private final GUIListener guiListener;

    public MainCommand(EnchantmentManager enchantmentManager, ConfigManager configManager,
                       EnchantGUI gui, GUIListener guiListener) {
        this.enchantmentManager = enchantmentManager;
        this.configManager = configManager;
        this.gui = gui;
        this.guiListener = guiListener;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender, label);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "help":
                sendHelp(sender, label);
                return true;

            case "list":
                return handleList(sender);

            case "gui":
                return handleGui(sender);

            case "enchant":
                return handleEnchant(sender, args);

            case "reload":
                return handleReload(sender);

            default:
                sendHelp(sender, label);
                return true;
        }
    }

    private void sendHelp(CommandSender sender, String label) {
        String header = configManager.getMessage("help_header");
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', header));
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                configManager.getMessage("help_list").replace("{cmd}", label)));
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                configManager.getMessage("help_gui").replace("{cmd}", label)));
        if (sender.hasPermission("customenchants.enchant")) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    configManager.getMessage("help_enchant").replace("{cmd}", label)));
        }
        if (sender.hasPermission("customenchants.reload")) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    configManager.getMessage("help_reload").replace("{cmd}", label)));
        }
    }

    private boolean handleList(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "===== 自定义附魔列表 =====");
        for (CustomEnchantment enchant : enchantmentManager.getAllEnabled()) {
            sender.sendMessage(ChatColor.AQUA + enchant.getDisplayName()
                    + ChatColor.GRAY + " (" + enchant.getId() + ")"
                    + ChatColor.WHITE + " 最大等级: " + enchant.getMaxLevel()
                    + ChatColor.GRAY + " | " + toChineseTrigger(enchant));
        }
        return true;
    }

    private boolean handleGui(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "该命令只能由玩家执行");
            return true;
        }
        if (!sender.hasPermission("customenchants.gui")) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    configManager.getPrefix() + configManager.getMessage("no_permission")));
            return true;
        }
        gui.open((Player) sender);
        return true;
    }

    private boolean handleEnchant(CommandSender sender, String[] args) {
        if (!sender.hasPermission("customenchants.enchant")) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    configManager.getPrefix() + configManager.getMessage("no_permission")));
            return true;
        }
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "该命令只能由玩家执行");
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "用法: /ce enchant <附魔ID> [等级]");
            return true;
        }

        Player player = (Player) sender;
        CustomEnchantment enchant = enchantmentManager.getById(args[1]);
        if (enchant == null) {
            String msg = configManager.getMessage("invalid_enchant").replace("{enchant}", args[1]);
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', configManager.getPrefix() + msg));
            return true;
        }

        int level = 1;
        if (args.length >= 3) {
            try {
                level = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "等级必须为数字");
                return true;
            }
        }
        level = Math.min(level, enchant.getMaxLevel());

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || item.getType() == Material.AIR) {
            sender.sendMessage(ChatColor.RED + "请手持要附魔的物品");
            return true;
        }

        enchantmentManager.applyEnchant(item, enchant, level);
        String success = configManager.getMessage("enchant_success")
                .replace("{item}", item.getType().name())
                .replace("{enchant}", enchant.getDisplayName())
                .replace("{level}", String.valueOf(level));
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', configManager.getPrefix() + success));
        return true;
    }

    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("customenchants.reload")) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                    configManager.getPrefix() + configManager.getMessage("no_permission")));
            return true;
        }
        configManager.reload();
        // 更新 GUI 保护标题（管理员可能改了 gui.title）
        guiListener.clearProtectedTitles();
        guiListener.addProtectedTitle(ChatColor.translateAlternateColorCodes('&',
                configManager.getGuiTitle()));
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                configManager.getPrefix() + configManager.getMessage("config_reloaded")));
        return true;
    }

    private String toChineseTrigger(CustomEnchantment enchant) {
        switch (enchant.getTrigger()) {
            case MELEE_ATTACK:    return "近战攻击触发";
            case PROJECTILE_HIT:  return "远程命中触发";
            case BLOCK_BREAK:     return "挖掘方块触发";
            case PLAYER_WALK:     return "行走触发";
            case PLAYER_HURT:     return "受伤触发";
            case PLAYER_DEATH:    return "死亡触发";
            case ARMOR_HURT:      return "护甲受伤触发";
            default:              return "其他";
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            completions.add("help");
            completions.add("list");
            if (sender.hasPermission("customenchants.gui")) completions.add("gui");
            if (sender.hasPermission("customenchants.enchant")) completions.add("enchant");
            if (sender.hasPermission("customenchants.reload")) completions.add("reload");
            return completions.stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("enchant")) {
            return enchantmentManager.getAllEnabled().stream()
                    .map(CustomEnchantment::getId)
                    .filter(s -> s.startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return completions;
    }
}
