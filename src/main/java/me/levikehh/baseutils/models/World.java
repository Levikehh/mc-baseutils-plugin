package me.levikehh.baseutils.models;

public class World {
    private final String playerId;
    private final String name;
    private final String gamemode;
    private final String type;
    private final String seed;

    public World(String playerId, String name, String gamemode, String type, String seed) {
        this.playerId = playerId;
        this.name = name;
        this.gamemode = gamemode;
        this.type = type;
        this.seed = seed;
    }

    public String getPlayerId() {
        return this.playerId;
    }

    public String getName() {
        return this.name;
    }

    public String getGamemode() {
        return this.gamemode;
    }

    public String getType() {
        return this.type;
    }

    public String getSeed() {
        return this.seed;
    }
}
