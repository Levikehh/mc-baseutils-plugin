package me.levikehh.baseutils.listeners;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import hu.nomindz.devkit.utils.MessageBuilder;
import me.levikehh.baseutils.BaseUtils;
import net.md_5.bungee.api.chat.ClickEvent;

public class PlayerDeathListener implements Listener {
    private final BaseUtils plugin;

    public PlayerDeathListener(BaseUtils plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        Player dead = event.getEntity();

        Location deathLocation = dead.getLocation();
        String coordinate = String.format("%.2f %.2f %.2f", deathLocation.getX(), deathLocation.getY(),
                deathLocation.getZ());

        MessageBuilder message = new MessageBuilder()
                .addSuccess("Don't worry, shit happens. Anyway, you can go back to wherever you died by clicking ")
                .addClickable("here",
                        new ClickEvent(ClickEvent.Action.RUN_COMMAND,
                                "/baseutils switch-world " + deathLocation.getWorld().getName() + " " + coordinate),
                        null)
                .addSuccess(" or by visiting ")
                .addVariable(coordinate);

        dead.spigot().sendMessage(message.build());
    }
}
