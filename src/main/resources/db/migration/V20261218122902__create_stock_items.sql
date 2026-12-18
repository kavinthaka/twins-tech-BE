CREATE TABLE stock_items (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sku varchar(50) NOT NULL UNIQUE CHECK (sku = btrim(sku) AND sku <> ''),
    name varchar(150) NOT NULL CHECK (btrim(name) <> ''),
    description text NOT NULL DEFAULT '',
    category_id integer NOT NULL REFERENCES categories (id),
    brand_id integer REFERENCES brands (id),
    item_condition varchar(10) NOT NULL DEFAULT 'NEW'
        CONSTRAINT ck_stock_items_condition CHECK (item_condition IN ('NEW', 'USED')),
    price numeric(12, 2) NOT NULL CHECK (price >= 0 AND price <> 'NaN'::numeric),
    qty integer NOT NULL DEFAULT 0 CHECK (qty >= 0),

    -- Ordered S3 object keys. The first image is the cover.
    image_keys text[] NOT NULL,
    specifications jsonb NOT NULL DEFAULT '{}'::jsonb
        CHECK (jsonb_typeof(specifications) = 'object'),

    is_active boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- JPA maintains updated_at on subsequent updates.
    updated_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version bigint NOT NULL DEFAULT 0,

    CONSTRAINT ck_stock_items_image_keys CHECK (
        array_ndims(image_keys) = 1
        AND cardinality(image_keys) BETWEEN 1 AND 5
        AND array_position(image_keys, NULL) IS NULL
        AND array_position(image_keys, '') IS NULL
    )
);

CREATE INDEX idx_stock_items_category_id ON stock_items (category_id);
CREATE INDEX idx_stock_items_brand_id ON stock_items (brand_id);
