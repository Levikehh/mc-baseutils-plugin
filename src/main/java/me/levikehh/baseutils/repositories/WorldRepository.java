package me.levikehh.baseutils.repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import hu.nomindz.devkit.utils.Result;
import me.levikehh.baseutils.BaseUtils;
import me.levikehh.baseutils.models.World;

public class WorldRepository {
    private static WorldRepository instance;
    private final BaseUtils plugin;

    private WorldRepository(BaseUtils plugin) {
        this.plugin = plugin;
    }

    public static WorldRepository getInstance(BaseUtils plugin) {
        if (instance == null) {
            instance = new WorldRepository(plugin);
        }

        return instance;
    }

    public Result<World> getWorldByName(String name) {
        String sql = "SELECT player_id, world_name, gamemode, world_type, seed FROM worlds WHERE world_name = ?";

        try (Connection conn = this.plugin.getDatabaseManager().getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String playerId = rs.getString("player_id");
                String worldName = rs.getString("world_name");
                String gamemode = rs.getString("gamemode");
                String worldType = rs.getString("world_type");
                String seed = rs.getString("seed");

                return Result.success(new World(playerId, worldName, gamemode, worldType, seed));
            }

            return Result.failure("World '" + name + "' not found");

        } catch (SQLException e) {
            this.plugin.getLogger().severe(e.getMessage());
            return Result.failure("Database error: " + e.getMessage());
        }
    }

    public Result<Integer> createWorld(World world) {
        String sql = "INSERT INTO worlds (player_id, world_name, gamemode, world_type, seed) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = this.plugin.getDatabaseManager().getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, world.getPlayerId());
            pstmt.setString(2, world.getName());
            pstmt.setString(3, world.getGamemode());
            pstmt.setString(4, world.getType());
            pstmt.setString(5, world.getSeed());

            pstmt.executeUpdate();

            // Get generated ID
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                return Result.success(rs.getInt(1));
            }
            return Result.failure("Failed to get generated ID");
        } catch (SQLException e) {
            this.plugin.getLogger().severe(e.getMessage());
            return Result.failure("Database error: " + e.getMessage());
        }
    }
}
