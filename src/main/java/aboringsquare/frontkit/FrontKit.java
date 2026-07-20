package aboringsquare.frontkit;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class FrontKit extends JavaPlugin {

    private SystemManager systemManager;

    @Override
    public void onEnable() {

        World world = Bukkit.getWorlds().getFirst();

        File folder = new File(
                world.getWorldFolder(),
                "frontkit"
        );

        if (!folder.exists()) {
            folder.mkdirs();
        }

        systemManager = new SystemManager(
                new File(folder, "systems.json")
        );

        getCommand("frontkit")
                .setExecutor(systemManager);

        Bukkit.getPluginManager()
                .registerEvents(
                        new ChatSystem(systemManager),
                        this
                );

        getCommand("frontkit").setExecutor(systemManager);
        getCommand("frontkit").setTabCompleter(systemManager);

        getLogger().info("FrontKit enabled");
    }

    @Override
    public void onDisable() {
        systemManager.save();
    }
}