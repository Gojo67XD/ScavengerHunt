package com.scavengerhunt;

import org.bukkit.plugin.java.JavaPlugin;

public final class ScavengerHunt extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("ScavengerHunt has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("ScavengerHunt has been disabled!");
    }
}