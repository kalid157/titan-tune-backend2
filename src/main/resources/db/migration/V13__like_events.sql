CREATE TABLE like_events (
    tracking_id        VARCHAR(255) PRIMARY KEY,
    client_tracking_id VARCHAR(255) NOT NULL,
    song_tracking_id   VARCHAR(255) NOT NULL,
    created_at         TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_like_events_song
    ON like_events (song_tracking_id);

CREATE INDEX idx_like_events_user_song
    ON like_events (client_tracking_id, song_tracking_id, created_at DESC);

-- ⭐ Migre les favoris existants en like_events (pour ne pas faire tomber le compteur à 0)
INSERT INTO like_events (tracking_id, client_tracking_id, song_tracking_id, created_at)
SELECT
    gen_random_uuid()::text,
    client_tracking_id,
    song_tracking_id,
    NOW()
FROM favorites;