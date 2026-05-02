package com.andjie.customenchants.util;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * 特效工具类 — 统一管理粒子效果和音效。
 * 所有附魔的特效都通过此类触发，方便统一开关控制。
 */
public class EffectManager {

    private final JavaPlugin plugin;
    private boolean particlesEnabled;
    private boolean soundsEnabled;

    public EffectManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.particlesEnabled = plugin.getConfig().getBoolean("particles.enabled", true);
        this.soundsEnabled = plugin.getConfig().getBoolean("sounds.enabled", true);
    }

    /** 重载配置 */
    public void reload() {
        this.particlesEnabled = plugin.getConfig().getBoolean("particles.enabled", true);
        this.soundsEnabled = plugin.getConfig().getBoolean("sounds.enabled", true);
    }

    // ---- 粒子 ----

    public void spawnParticle(Location loc, Particle particle, int count, double offsetX, double offsetY, double offsetZ) {
        if (!particlesEnabled) return;
        loc.getWorld().spawnParticle(particle, loc, count, offsetX, offsetY, offsetZ, 0);
    }

    public void spawnLightningEffect(Location loc) {
        if (!particlesEnabled) return;
        if (!plugin.getConfig().getBoolean("particles.lightning_strike", true)) return;

        World world = loc.getWorld();
        world.spawnParticle(Particle.FIREWORKS_SPARK, loc, 30, 2, 2, 2, 0.1);
        world.spawnParticle(Particle.CRIT_MAGIC, loc, 20, 1, 1, 1, 0.5);
    }

    public void spawnFrostEffect(Location loc) {
        if (!particlesEnabled) return;
        if (!plugin.getConfig().getBoolean("particles.frozen_step", true)) return;

        loc.getWorld().spawnParticle(Particle.SNOW_SHOVEL, loc, 10, 1, 0.5, 1, 0.01);
        loc.getWorld().spawnParticle(Particle.SNOWBALL, loc, 5, 1, 0, 1, 0);
    }

    // ---- 音效 ----

    public void playSound(Location loc, Sound sound) {
        playSound(loc, sound, 1.0f, 1.0f);
    }

    public void playSound(Location loc, Sound sound, float volume, float pitch) {
        if (!soundsEnabled) return;
        loc.getWorld().playSound(loc, sound, volume, pitch);
    }

    public void playSound(Player player, String configKey, Sound defaultSound) {
        if (!soundsEnabled) return;
        String soundName = plugin.getConfig().getString("sounds." + configKey);
        Sound sound;
        try {
            sound = (soundName != null) ? Sound.valueOf(soundName) : defaultSound;
        } catch (IllegalArgumentException e) {
            sound = defaultSound;
        }
        player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
    }
}
