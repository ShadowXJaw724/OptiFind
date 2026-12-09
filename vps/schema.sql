CREATE EXTENSION IF NOT EXISTS postgis;
CREATE TABLE IF NOT EXISTS participants (
  team_id TEXT NOT NULL, id TEXT NOT NULL, name TEXT NOT NULL, role TEXT NOT NULL,
  position GEOGRAPHY(POINT, 4326), position_ts_ms BIGINT, battery_level INT,
  connection_state TEXT, visibility_radius DOUBLE PRECISION DEFAULT 0,
  skills TEXT[] DEFAULT '{}', languages TEXT[] DEFAULT '{}', resources JSONB DEFAULT '[]'::jsonb,
  updated_at TIMESTAMPTZ DEFAULT now(), PRIMARY KEY (team_id, id)
);
CREATE TABLE IF NOT EXISTS attention_points (
  team_id TEXT NOT NULL, id TEXT NOT NULL, title TEXT NOT NULL, label TEXT, notes TEXT,
  position GEOGRAPHY(POINT, 4326), created_by TEXT, updated_at_ms BIGINT,
  PRIMARY KEY (team_id, id)
);
CREATE TABLE IF NOT EXISTS team_governance (
  team_id TEXT PRIMARY KEY, epoch BIGINT NOT NULL, leader_id TEXT NOT NULL,
  deputy_ids TEXT[] DEFAULT '{}', ai_mode TEXT NOT NULL, updated_by TEXT, updated_at_ms BIGINT
);