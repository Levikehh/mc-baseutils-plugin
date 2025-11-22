package me.levikehh.baseutils.managers;

import java.io.UncheckedIOException;
import java.nio.file.NoSuchFileException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import hu.nomindz.devkit.data.AsyncDataStore;
import hu.nomindz.devkit.utils.Result;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput.OptionEntry;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import me.levikehh.baseutils.BaseUtils;
import me.levikehh.baseutils.data.InventorySnapshot;
import me.levikehh.baseutils.data.InventorySnapshotSerializer;
import me.levikehh.baseutils.models.World;
import me.levikehh.baseutils.repositories.WorldRepository;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

public class WorldManager {
    private static WorldManager instance;
    private final BaseUtils plugin;
    private final WorldRepository repository;
    private final AsyncDataStore<InventorySnapshot> dataStore;

    private WorldManager(BaseUtils plugin) {
        this.plugin = plugin;
        this.repository = WorldRepository.getInstance(this.plugin);

        this.dataStore = AsyncDataStore.get(this.plugin, "inventories", new InventorySnapshotSerializer());
    }

    public static WorldManager getInstance(BaseUtils plugin) {
        if (instance == null) {
            instance = new WorldManager(plugin);
        }

        return instance;
    }

    public void switchWorld(String name, Player player, Location location) {
        // Check if the world exists in the db
        Result<World> worldExists = this.repository.getWorldByName(name);
        if (worldExists.isFailure()) {
            // if not we start the create session with the provided name
            this.startCreateSession(player, name);
            return;
        }

        // Now we check if the world is loaded or not on the server
        World world = worldExists.getValue();
        if (this.plugin.getServer().getWorld(name) == null) {
            // .createWorld will load the world if it's data exists so we are good here
            this.plugin.getServer().createWorld(new WorldCreator(name));
        }

        // Set our world for the location so we travel
        if (location == null) {
            // TODO later save last location so we can insta tp back and forth
            location = new Location(player.getWorld(), 0, 0, 0);
        }
        location.setWorld(this.plugin.getServer().getWorld(name));
        int safeY = location.getWorld().getHighestBlockYAt(location.getBlockX(), location.getBlockZ());
        location.setY(safeY);

        // Player teleported and their last saved inventory in this world gets loaded
        player.teleport(location);
    }

    public void startCreateSession(Player player, String name) {
        Dialog dialog = Dialog.create(builder -> builder
                .empty()
                .base(DialogBase.builder(Component.text("World creator"))
                        .canCloseWithEscape(true)
                        .inputs(List.of(
                                DialogInput.text("world_name", Component.text("World name")).initial(name).width(150)
                                        .build(),
                                DialogInput.singleOption("gamemode", Component.text("Game mode"),
                                        List.of(
                                                OptionEntry.create("survival", Component.text("Survival"), true),
                                                OptionEntry.create("creative", Component.text("Creative"), false)))
                                        .width(150)
                                        .build(),
                                DialogInput.singleOption("world_type", Component.text("World type"),
                                        List.of(
                                                OptionEntry.create("default", Component.text("Default"), true),
                                                OptionEntry.create("superflat", Component.text("Superflat"), false),
                                                OptionEntry.create("void", Component.text("Void"), false)))
                                        .width(150)
                                        .build(),
                                DialogInput.text("seed", Component.text("Seed")).width(150).build()))
                        .build())
                .type(DialogType.confirmation(
                        ActionButton.create(
                                Component.text("Create world"),
                                Component.text("Create the world you configured"),
                                100,
                                DialogAction.customClick(Key.key("baseutils:user_input/confirm"), null)),
                        ActionButton.create(
                                Component.text("Discard"),
                                Component.text("Discards this session and closes the dialog"),
                                100,
                                null))));

        player.showDialog(dialog);
    }

    public void createWorld(Player player, String name, String gamemode, String type, String seed) {
        WorldCreator creator = new WorldCreator(name);

        creator.bonusChest(false);
        creator.hardcore(false);

        if (seed != null) {
            long normalizedSeed;
            try {
                normalizedSeed = Long.parseLong(seed);
            } catch (NumberFormatException exception) {
                normalizedSeed = seed.hashCode();
            }

            creator.seed(normalizedSeed);
        }

        switch (type) {
            case "default":
                creator.generateStructures(true);
                creator.type(WorldType.NORMAL);
                break;
            case "superflat":
                creator.generateStructures(true);
                creator.type(WorldType.FLAT);
                break;
            case "void":
                creator.generateStructures(false);
                creator.generator(new EmptyChunkGenerator());
                break;
            default:
                break;
        }

        // Create the world in db ...
        String worldSeed = Long.toString(creator.seed());
        World world = new World(player.getUniqueId().toString(), name, gamemode, type, worldSeed);
        this.repository.createWorld(world);
        // ... then proceed to generate the world itself
        this.plugin.getServer().createWorld(creator);
    }

    public void handleWorldChange(Player player, org.bukkit.World from, org.bukkit.World to) {
        if (from == null || to == null) {
            return;
        }

        String fromGroup = this.getWorldGroupId(from);
        String toGroup = this.getWorldGroupId(to);

        if (fromGroup.equals(toGroup)) {
            return;
        }

        InventorySnapshot currentInventorySnapshot = this.snapshot(player);

        this.dataStore.save(this.inventoryPathForPlayer(fromGroup, player.getUniqueId()), currentInventorySnapshot)
                .exceptionally(exception -> {
                    this.plugin.getLogger()
                            .warning("Failed to save inventory for player " + player.getName() + " in world "
                                    + fromGroup + ". Details: " + exception.getMessage());
                    return null;
                });

        this.dataStore.load(this.inventoryPathForPlayer(toGroup, player.getUniqueId()))
                .handle((optionalSnapshot, exception) -> {
                    Bukkit.getScheduler().runTask(this.plugin, () -> {
                        if (exception != null) {
                            Throwable cause = exception instanceof UncheckedIOException ? exception.getCause()
                                    : exception;
                            if (cause instanceof NoSuchFileException || (cause != null && cause.getMessage() != null
                                    && cause.getMessage().contains("NoSuchFileException"))) {
                                this.clearInventory(player);
                                this.plugin.getLogger()
                                        .info("No saved inventory for " + player.getName() + " in world " + toGroup);
                            } else {
                                this.clearInventory(player);
                                this.plugin.getLogger()
                                        .info("Failed to load inventory for " + player.getName() + " in world "
                                                + toGroup);
                            }
                        } else if (optionalSnapshot.isEmpty()) {
                            this.clearInventory(player);
                        } else {
                            this.applySnapshot(player, optionalSnapshot.get());
                        }
                    });
                    return null;
                });
    }

    private String getWorldGroupId(org.bukkit.World world) {
        return getWorldGroupId(world.getName());
    }

    private String getWorldGroupId(String worldName) {
        if (worldName.endsWith("_nether")) {
            return worldName.substring(0, worldName.length() - "_nether".length());
        }
        if (worldName.endsWith("_the_end")) {
            return worldName.substring(0, worldName.length() - "_the_end".length());
        }
        return worldName;
    }

    private String inventoryPathForPlayer(String logicalWorldId, UUID playerId) {
        return logicalWorldId + "/" + playerId.toString();
    }

    public InventorySnapshot snapshot(Player p) {
        PlayerInventory inv = p.getInventory();
        // storage = 36 (hotbar + main). Do not include armor/offhand here.
        ItemStack[] storage = inv.getStorageContents();
        ItemStack[] armor = inv.getArmorContents();

        // "Extra" typically includes offhand (and any extra impl slots).
        ItemStack[] extra;
        try {
            extra = inv.getExtraContents();
        } catch (NoSuchMethodError e) {
            extra = new ItemStack[] { inv.getItemInOffHand() };
        }

        return new InventorySnapshot(
                deepCopy(storage),
                deepCopy(armor),
                deepCopy(extra));
    }

    public void clearInventory(Player player) {
        InventorySnapshot snapshot = InventorySnapshot.emptyFor(player);
        this.applySnapshot(player, snapshot);
    }

    public void applySnapshot(Player p, InventorySnapshot snap) {
        PlayerInventory inv = p.getInventory();
        inv.setStorageContents(deepCopy(snap.storage()));
        inv.setArmorContents(deepCopy(snap.armor()));
        try {
            inv.setExtraContents(deepCopy(snap.extra()));
        } catch (NoSuchMethodError e) {
            if (snap.extra().length > 0)
                inv.setItemInOffHand(snap.extra()[0] == null ? null : snap.extra()[0].clone());
        }
        p.updateInventory();
    }

    public ItemStack[] deepCopy(ItemStack[] src) {
        return Arrays.stream(src).map(it -> it == null ? null : it.clone()).toArray(ItemStack[]::new);
    }
}
