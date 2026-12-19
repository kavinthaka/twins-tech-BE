ALTER TABLE brands ADD COLUMN is_deleted boolean NOT NULL DEFAULT false;
ALTER TABLE categories ADD COLUMN is_deleted boolean NOT NULL DEFAULT false;
ALTER TABLE stock_items ADD COLUMN is_deleted boolean NOT NULL DEFAULT false;
