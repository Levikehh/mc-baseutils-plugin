CREATE TABLE IF NOT EXISTS worlds (
  id           INTEGER PRIMARY KEY AUTOINCREMENT,
  player_id    TEXT      NOT NULL,
  world_name   TEXT      NOT NULL UNIQUE,
  gamemode     TEXT      NOT NULL,
  world_type   TEXT      NOT NULL,
  seed         TEXT,
  created_at   DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT OR IGNORE INTO worlds (
  player_id,
  world_name,
  gamemode,
  world_type
) VALUES (
  "0d7acb6d-420e-496e-a151-feb8aab214ef",
  "tesztelgetes",
  "survival",
  "default"
);

INSERT OR IGNORE INTO worlds (
  player_id,
  world_name,
  gamemode,
  world_type
) VALUES (
  "0d7acb6d-420e-496e-a151-feb8aab214ef",
  "world_tesztelgetes",
  "creative",
  "default"
);

INSERT OR IGNORE INTO worlds (
  player_id,
  world_name,
  gamemode,
  world_type
) VALUES (
  "0d7acb6d-420e-496e-a151-feb8aab214ef",
  "world",
  "survival",
  "default"
);
