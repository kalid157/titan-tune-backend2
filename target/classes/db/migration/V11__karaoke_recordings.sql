CREATE TABLE karaoke_recordings (
    tracking_id        VARCHAR(255) PRIMARY KEY,
    user_tracking_id   VARCHAR(255) NOT NULL,
    song_tracking_id   VARCHAR(255),
    titre              VARCHAR(255) NOT NULL,
    mime_type          VARCHAR(100) NOT NULL,
    duration_seconds   INTEGER,
    size_bytes         BIGINT NOT NULL,
    audio_data         BYTEA,               -- stockage binaire (fallback sans MinIO)
    audio_url          VARCHAR(1024),       -- rempli si MinIO/S3 est branché
    created_at         TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMP NOT NULL DEFAULT NOW(),
    expires_at         TIMESTAMP NOT NULL,
    deleted_at         TIMESTAMP
);

CREATE INDEX idx_karaoke_user_active
    ON karaoke_recordings (user_tracking_id, expires_at)
    WHERE deleted_at IS NULL;