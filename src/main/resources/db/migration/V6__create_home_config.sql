CREATE TABLE IF NOT EXISTS home_config (
    id INT PRIMARY KEY DEFAULT 1,
    background_image_url VARCHAR(500),
    featured_title VARCHAR(255),
    featured_subtitle VARCHAR(255),
    featured_artist VARCHAR(255),
    featured_image_url VARCHAR(500),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Insertion des données par défaut (au cas où le dashboard ne l'a pas encore modifié)
INSERT INTO home_config (id, background_image_url, featured_title, featured_subtitle, featured_artist, featured_image_url)
VALUES (1, '', 'Happier Than Ever', 'New Album', 'Billie Eilish', '')
ON CONFLICT (id) DO NOTHING;