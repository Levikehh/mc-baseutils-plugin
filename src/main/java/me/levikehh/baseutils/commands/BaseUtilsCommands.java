package me.levikehh.baseutils.commands;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import hu.nomindz.devkit.command.CommandBase;
import hu.nomindz.devkit.command.CommandProvider;
import hu.nomindz.devkit.command.ComplexPermission;
import hu.nomindz.devkit.command.Param;
import hu.nomindz.devkit.command.ParamTypes;
import me.levikehh.baseutils.BaseUtils;

public class BaseUtilsCommands implements CommandProvider {
    @Override
    public List<CommandBase> provide(JavaPlugin raw) {
        BaseUtils plugin = (BaseUtils) raw;

        CommandBase tp = CommandBase.of("tp")
                .playerOnly()
                .param(Param.of("location", ParamTypes.LOCATION_XYZ).build())
                .executor((server, sender, args) -> {
                    Player player = (Player) sender;
                    Location location = (Location) args.get("location");

                    player.teleport(location);
                })
                .build();

        CommandBase worldCreator = CommandBase.of("world-creator")
                .alias("wc")
                .playerOnly()
                .param(Param.of("name", ParamTypes.STRING).optional().build())
                .executor((server, sender, args) -> {
                    Player player = (Player) sender;

                    String worldName = (String) args.get("name");
                    plugin.getWorldManager().startCreateSession(player, worldName);
                })
                .build();

        CommandBase switchWorld = CommandBase.of("switch-world")
                .alias("sw")
                .playerOnly()
                .param(Param.of("world", ParamTypes.STRING).build())
                .param(Param.of("location", ParamTypes.LOCATION_XYZ).optional().build())
                .executor((server, sender, args) -> {
                    Player player = (Player) sender;

                    String worldName = (String) args.get("world");
                    Location location = (Location) args.get("location");

                    plugin.getWorldManager().switchWorld(worldName, player, location);
                })
                .build();

        CommandBase lastDeath = CommandBase.of("lastdeath")
                .playerOnly()
                .permission(ComplexPermission.all("baseutils.debug"))
                .executor((server, sender, args) -> {
                    Player player = (Player) sender;

                    Location lastDeathLocation = player.getLastDeathLocation();
                    player.teleport(lastDeathLocation);
                })
                .build();

        CommandBase enderChest = CommandBase.of("enderchest")
                .alias("ec")
                .playerOnly()
                .executor((server, sender, args) -> {
                    Player player = (Player) sender;

                    player.openInventory(player.getEnderChest());
                })
                .build();

        CommandBase root = CommandBase.of("baseutils")
                .alias("utils")
                .alias("bu")
                .child(tp)
                .child(lastDeath)
                .child(enderChest)
                .child(switchWorld)
                .child(worldCreator)
                .build();

        return List.of(root, enderChest, switchWorld, worldCreator);
    }
}
