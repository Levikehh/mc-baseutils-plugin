package me.levikehh.baseutils.listeners;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldLoadEvent;

import hu.nomindz.devkit.utils.MessageBuilder;
import io.papermc.paper.connection.PlayerGameConnection;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.event.player.PlayerCustomClickEvent;
import me.levikehh.baseutils.BaseUtils;
import net.kyori.adventure.key.Key;
import net.md_5.bungee.api.chat.ClickEvent;

public class DialogListener implements Listener {
    private final BaseUtils plugin;
    private Map<String, Player> pendingWorldInvites;

    public DialogListener(BaseUtils plugin) {
        this.plugin = plugin;
        this.pendingWorldInvites = new ConcurrentHashMap<>();
    }

    @EventHandler
    public void onCreateWorld(PlayerCustomClickEvent event) {
        if (!event.getIdentifier().equals(Key.key("baseutils:user_input/confirm"))) {
            return;
        }

        if (!(event.getCommonConnection() instanceof PlayerGameConnection conn)) {
            return;
        }

        DialogResponseView view = event.getDialogResponseView();
        if (view == null) {
            return;
        }

        String worldName = view.getText("world_name");
        String gamemode = view.getText("gamemode");
        String worldType = view.getText("world_type");
        String seed = view.getText("seed");

        seed = seed.trim();
        seed = seed.length() > 0 ? seed : null;
        this.pendingWorldInvites.put(worldName, conn.getPlayer());
        this.plugin.getWorldManager().createWorld(conn.getPlayer(), worldName, gamemode, worldType, seed);
    }

    @EventHandler
    public void onWorldLoaded(WorldLoadEvent event) {
        World world = event.getWorld();

        if (this.pendingWorldInvites.containsKey(world.getName())) {
            Player player = this.pendingWorldInvites.get(world.getName());
            player.spigot()
                    .sendMessage(new MessageBuilder().addVariable(world.getName())
                            .addSuccess(" is successfully generated! Click ")
                            .addClickable("here", new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/baseutils switch-world " + world.getName()), null)
                            .addSuccess(" to teleport there")
                            .build());

            this.pendingWorldInvites.remove(world.getName());
        }
    }
}
