package me.levikehh.baseutils.config;

import java.util.List;

import hu.nomindz.devkit.config.BaseConfig;
import hu.nomindz.devkit.config.DatabaseConfig;
import jakarta.validation.constraints.*;

public record BaseUtilsConfig(
        @Min(1) int config_version,
        DatabaseConfig database,
        WorldManager world_manager) implements BaseConfig {
    public record WorldManager(
            List<String> loaded_worlds) {
    }
}
