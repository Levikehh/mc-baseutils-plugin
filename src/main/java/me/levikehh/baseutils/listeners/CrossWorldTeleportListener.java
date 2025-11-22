package me.levikehh.baseutils.listeners;

import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;

import me.levikehh.baseutils.BaseUtils;
import me.levikehh.baseutils.managers.WorldManager;

public class CrossWorldTeleportListener implements Listener {
    private final BaseUtils plugin;
    private final WorldManager manager;

    public CrossWorldTeleportListener(BaseUtils plugin) {
        this.plugin = plugin;
        this.manager = this.plugin.getWorldManager();
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onChangeWorld(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        World from = event.getFrom();
        World to = player.getWorld();

        this.manager.handleWorldChange(player, from, to);
    }
}
