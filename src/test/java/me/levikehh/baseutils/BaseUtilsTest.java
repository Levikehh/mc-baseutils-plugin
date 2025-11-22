package me.levikehh.baseutils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.mockbukkit.mockbukkit.world.WorldMock;

public class BaseUtilsTest {
    private ServerMock server;
    private BaseUtils plugin;

    @BeforeEach
    public void setUp() {
        this.server = MockBukkit.mock();
        this.plugin = MockBukkit.load(BaseUtils.class);
    }

    @AfterEach
    public void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    public void inititialize() {
        // Test if server mocking works
        assertNotNull(this.server, "ServerMock can not be null after setUp");
        // Test if plugin loading works
        assertNotNull(this.plugin, "Plugin can not be null after setUp");
        assertTrue(this.plugin.isEnabled(), "Plugin should be enabled");
    }

    @Test
    public void test_tp() {
        PlayerMock player = this.server.addPlayer();

        // Get server world
        World world = this.server.getWorld("world");
        assertNotNull(world, "World not found");

        // Place player somewhere in the world
        player.teleport(new Location(world, 10, 0, 10));

        // Run command
        boolean ok = this.server.dispatchCommand(player, "baseutils tp 0 0 0");
        assertTrue(ok, "tp command could not execute");

        // Get updated player location
        Location updatedLocation = player.getLocation();
        assertEquals(0.0, updatedLocation.getX(), 0.0001, "X coordinate not matching expected value");
        assertEquals(0.0, updatedLocation.getY(), 0.0001, "Y coordinate not matching expected value");
        assertEquals(0.0, updatedLocation.getZ(), 0.0001, "Z coordinate not matching expected value");
    }

    @Test
    public void test_lastdeath() {
        PlayerMock player = this.server.addPlayer();

        // Give player permission to use this command
        player.addAttachment(this.plugin, "baseutils.debug", true);

        // Get server world
        World world = this.server.getWorld("world");
        assertNotNull(world, "World not found");

        // Set last death location
        Location lastDeathLocation = new Location(world, 100, 100, 100);
        player.setLastDeathLocation(lastDeathLocation);

        // Place player somewhere in the world
        player.teleport(new Location(world, 50, 50, 50));

        // Run command
        boolean ok = player.performCommand("baseutils lastdeath");
        assertTrue(ok, "lastdeath command could not execute");

        // Get updated player location
        Location updatedLocation = player.getLocation();
        assertEquals(lastDeathLocation.getX(), updatedLocation.getX(), 0.0001,
                "X coordinate not matching expected value");
        assertEquals(lastDeathLocation.getY(), updatedLocation.getY(), 0.0001,
                "Y coordinate not matching expected value");
        assertEquals(lastDeathLocation.getZ(), updatedLocation.getZ(), 0.0001,
                "Z coordinate not matching expected value");
    }

    @Test
    public void test_enderchest() {
        PlayerMock player = this.server.addPlayer();

        // Run command
        boolean ok = player.performCommand("baseutils enderchest");
        assertTrue(ok, "enderchest command could not execute");

        // Check if any inventory been opened ...
        assertNotNull(player.getOpenInventory(), "Player should have an open inventory");
        // ... and if it is the player's enderchest
        assertSame(player.getEnderChest(), player.getOpenInventory().getTopInventory(),
                "Open inventory should be the enderchest");
    }

    @Test
    public void test_deathlistener() {
        // Initialize custom PlayerMock to be able to catch bungee messages
        SpyPlayerMock player = new SpyPlayerMock(this.server, "Test");
        this.server.addPlayer(player);

        // Get server world
        World world = this.server.getWorld("world");
        assertNotNull(world, "World not found");

        // Set death location
        Location deathLocation = new Location(world, 100, 100, 100);
        player.setLocation(deathLocation);

        // Create and call event to trigger chat message
        PlayerDeathEvent event = new PlayerDeathEvent(player, DamageSource.builder(DamageType.FALL).build(),
                List.of(), 0, "died in testing");
        this.server.getPluginManager().callEvent(event);

        // Get the message
        String message = player.nextBugeeMessage();

        // Check if it has the correct clickable text and location
        assertTrue(message.contains("[here]"), "Could not find clickable text '[here]' in message");
        assertTrue(message.contains(
                String.format("%.2f %.2f %.2f", deathLocation.getX(), deathLocation.getY(), deathLocation.getZ())),
                "Could not find location in message");
    }
}
