-- Ajout de la colonne visibilite à la table playlists
ALTER TABLE playlists ADD COLUMN IF NOT EXISTS visibilite BOOLEAN NOT NULL DEFAULT TRUE;