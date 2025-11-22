package me.levikehh.baseutils;

import java.util.List;

import org.bukkit.WorldCreator;
import hu.nomindz.devkit.BasePlugin;
import hu.nomindz.devkit.command.CommandRegistry;
import me.levikehh.baseutils.commands.BaseUtilsCommands;
import me.levikehh.baseutils.config.BaseUtilsConfig;
import me.levikehh.baseutils.listeners.CrossWorldTeleportListener;
import me.levikehh.baseutils.listeners.DialogListener;
import me.levikehh.baseutils.listeners.PlayerDeathListener;
import me.levikehh.baseutils.managers.WorldManager;
import me.levikehh.baseutils.repositories.WorldRepository;

public class BaseUtils extends BasePlugin<BaseUtils, BaseUtilsConfig> {
    private CommandRegistry commands;
    private WorldManager worldManager;
    private WorldRepository worldRepository;

    protected BaseUtils self() {
        return this;
    }

    protected Class<BaseUtilsConfig> configClass() {
        return BaseUtilsConfig.class;
    }

    @Override
    public void onEnable() {
        super.onEnable();

        this.worldManager = WorldManager.getInstance(this);
        this.worldRepository = WorldRepository.getInstance(this);

        this.registerListeners();
        this.registerCommands();

        List<String> preloadWorlds = this.config().world_manager().loaded_worlds();
        for (String worldName : preloadWorlds) {
            this.getServer().createWorld(new WorldCreator(worldName));
        }

        getLogger().info("BaseUtils plugin enabled");
    }

    @Override
    public void onDisable() {
        super.onDisable();

        getLogger().info("BaseUtils plugin disabled");
    }

    private void registerCommands() {
        this.commands = new CommandRegistry(this);

        this.commands.registerAll(new BaseUtilsCommands());

        getLogger().info("Commands registered");
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new CrossWorldTeleportListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new DialogListener(this), this);

        getLogger().info("Listeners registered");
    }

    public WorldManager getWorldManager() {
        return this.worldManager;
    }

    public WorldRepository getWorldRepository() {
        return this.worldRepository;
    }
}
