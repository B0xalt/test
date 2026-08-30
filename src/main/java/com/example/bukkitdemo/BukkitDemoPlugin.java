package com.example.bukkitdemo;

import com.example.bukkitdemo.commands.GreetCommand;
import com.example.bukkitdemo.commands.WarpCommand;
import com.example.bukkitdemo.listeners.PlayerJoinListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class BukkitDemoPlugin extends JavaPlugin {

    private WarpManager warpManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.warpManager = new WarpManager(this);

        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this), this);

        getCommand("greet").setExecutor(new GreetCommand());
        WarpCommand warpCommand = new WarpCommand(warpManager);
        getCommand("setwarp").setExecutor(warpCommand);
        getCommand("warp").setExecutor(warpCommand);

        getLogger().info("BukkitDemo enabled.");
    }

    @Override
    public void onDisable() {
        if (warpManager != null) {
            warpManager.save();
        }
        getLogger().info("BukkitDemo disabled.");
    }

    public WarpManager getWarpManager() {
        return warpManager;
    }
}
