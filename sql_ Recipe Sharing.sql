
CREATE TABLE users (
    id            INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(10)  NOT NULL DEFAULT 'USER'
                  CHECK (role IN ('ADMIN', 'USER'))
);

CREATE TABLE categories (
    id   INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE recipes (
    id           INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id      INTEGER      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title        VARCHAR(150) NOT NULL,
    description  VARCHAR(100) NOT NULL,
    instructions TEXT         NOT NULL,
    photo_path   VARCHAR(255),
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE recipe_categories (
    recipe_id   INTEGER NOT NULL REFERENCES recipes(id)    ON DELETE CASCADE,
    category_id INTEGER NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    PRIMARY KEY (recipe_id, category_id)
);

CREATE INDEX idx_recipes_user_id            ON recipes(user_id);
CREATE INDEX idx_recipe_categories_category ON recipe_categories(category_id);