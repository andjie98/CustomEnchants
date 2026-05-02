package com.andjie.customenchants.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

import java.util.HashSet;
import java.util.Set;

/**
 * GUI 监听器 — 防止玩家移动或拿走 GUI 中的物品。
 * 支持动态配置的 GUI 标题，重载配置后通过 addProtectedTitle 更新。
 */
public class GUIListener implements Listener {

    private final Set<String> protectedTitles = new HashSet<>();

    public void addProtectedTitle(String title) {
        protectedTitles.add(title);
    }

    public void clearProtectedTitles() {
        protectedTitles.clear();
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (protectedTitles.contains(event.getView().getTitle())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (protectedTitles.contains(event.getView().getTitle())) {
            event.setCancelled(true);
        }
    }
}
