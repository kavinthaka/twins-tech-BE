CREATE TABLE categories (
    id            integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    parent_id     integer REFERENCES categories (id) ON DELETE RESTRICT,
    name          varchar(100) NOT NULL UNIQUE CHECK (btrim(name) <> ''),
    slug          varchar(150) NOT NULL UNIQUE CHECK (btrim(slug) <> ''),
    display_order integer      NOT NULL DEFAULT 1000 CHECK (display_order >= 0),
    is_active     boolean      NOT NULL DEFAULT true,
    CONSTRAINT ck_categories_parent CHECK (parent_id IS DISTINCT FROM id)
);

CREATE INDEX idx_categories_parent_order ON categories (parent_id, display_order);
