CREATE TABLE product_images (
    id uuid PRIMARY KEY,
    product_id bigint NOT NULL CHECK (product_id > 0),
    object_key text NOT NULL UNIQUE,
    content_type text NOT NULL,
    bytes bigint NOT NULL CHECK (bytes BETWEEN 1 AND 5242880),
    created_at timestamptz NOT NULL DEFAULT now(),
    confirmed_at timestamptz
);

CREATE INDEX product_images_visible ON product_images(product_id, confirmed_at)
    WHERE confirmed_at IS NOT NULL;
