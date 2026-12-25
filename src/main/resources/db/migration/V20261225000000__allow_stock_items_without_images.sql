ALTER TABLE stock_items DROP CONSTRAINT ck_stock_items_image_keys;

ALTER TABLE stock_items ADD CONSTRAINT ck_stock_items_image_keys CHECK (
    cardinality(image_keys) <= 5
    AND (cardinality(image_keys) = 0 OR array_ndims(image_keys) = 1)
    AND array_position(image_keys, NULL) IS NULL
    AND array_position(image_keys, '') IS NULL
);
