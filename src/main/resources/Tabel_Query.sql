-- =====================================================================
-- Recipe Sharing App - PostgreSQL schema
-- =====================================================================

CREATE EXTENSION IF NOT EXISTS citext;   -- case-insensitive text (unique username/kategori)
CREATE EXTENSION IF NOT EXISTS pg_trgm;  -- index untuk pencarian ILIKE '%keyword%'

-- ---------------------------------------------------------------------
-- 1. USERS
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      CITEXT       NOT NULL UNIQUE,
    full_name     VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,              -- simpan hash (bcrypt/argon2), BUKAN password asli
    role          VARCHAR(10)  NOT NULL DEFAULT 'user'
                  CHECK (role IN ('admin', 'user')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------
-- 2. CATEGORIES (nama unik, case-insensitive: "Pedas" == "pedas")
-- ---------------------------------------------------------------------
CREATE TABLE categories (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name       CITEXT      NOT NULL UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------
-- 3. RECIPES
--    ON DELETE CASCADE: hapus user -> semua resepnya ikut terhapus
-- ---------------------------------------------------------------------
CREATE TABLE recipes (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id      BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title        VARCHAR(200) NOT NULL,
    photo_path   VARCHAR(500) NOT NULL,               -- path/URL file, bukan binary
    description  VARCHAR(100) NOT NULL CHECK (char_length(description) <= 100),
    instructions TEXT         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------
-- 4. RECIPE_CATEGORIES (many-to-many)
--    Hapus kategori -> hanya relasi yang hilang, resep tetap ada
--    Hapus resep    -> relasinya ikut hilang
-- ---------------------------------------------------------------------
CREATE TABLE recipe_categories (
    recipe_id   BIGINT NOT NULL REFERENCES recipes(id)    ON DELETE CASCADE,
    category_id BIGINT NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    PRIMARY KEY (recipe_id, category_id)
);

-- ---------------------------------------------------------------------
-- INDEXES
-- ---------------------------------------------------------------------
CREATE INDEX idx_recipes_user_id        ON recipes (user_id);            -- FK + cascade delete cepat
CREATE INDEX idx_recipes_created_at     ON recipes (created_at DESC);    -- list terbaru + paginasi
CREATE INDEX idx_recipe_cat_category_id ON recipe_categories (category_id); -- filter & statistik kategori

-- Pencarian substring (ILIKE '%...%') -> trigram GIN
CREATE INDEX idx_users_username_trgm  ON users      USING gin (username  gin_trgm_ops);
CREATE INDEX idx_users_fullname_trgm  ON users      USING gin (full_name gin_trgm_ops);
CREATE INDEX idx_categories_name_trgm ON categories USING gin (name      gin_trgm_ops);
CREATE INDEX idx_recipes_title_trgm   ON recipes    USING gin (title       gin_trgm_ops);
CREATE INDEX idx_recipes_desc_trgm    ON recipes    USING gin (description gin_trgm_ops);

-- ---------------------------------------------------------------------
-- TRIGGER: auto-update recipes.updated_at
-- ---------------------------------------------------------------------
CREATE OR REPLACE FUNCTION set_updated_at() RETURNS trigger AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_recipes_updated_at
BEFORE UPDATE ON recipes
FOR EACH ROW EXECUTE FUNCTION set_updated_at();


