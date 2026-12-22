ALTER TABLE song_ecouter
    ADD COLUMN IF NOT EXISTS city         VARCHAR(120),
    ADD COLUMN IF NOT EXISTS country      VARCHAR(120),
    ADD COLUMN IF NOT EXISTS country_code VARCHAR(8);

CREATE INDEX IF NOT EXISTS idx_song_ecouter_city
    ON song_ecouter (song_tracking_id, city, listened_at);

CREATE INDEX IF NOT EXISTS idx_song_ecouter_global_city
    ON song_ecouter (city, listened_at);

CREATE INDEX IF NOT EXISTS idx_song_ecouter_country
    ON song_ecouter (country_code, listened_at);