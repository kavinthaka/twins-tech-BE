package com.twinstech.ecom.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

@Repository
public class ProductImageRepository {
    private final JdbcClient db;

    public ProductImageRepository(JdbcClient db) {
        this.db = db;
    }

    public record StoredImage(String key, String type, long size) {}
    public record ImageKey(UUID id, String key) {}

    public void insert(UUID id, long productId, String key, String type, long size) {
        db.sql("""
                INSERT INTO product_images(id, product_id, object_key, content_type, bytes)
                VALUES (?, ?, ?, ?, ?)
                """).params(id, productId, key, type, size).update();
    }

    public Optional<StoredImage> find(long productId, UUID id) {
        return db.sql("SELECT object_key, content_type, bytes FROM product_images WHERE product_id=? AND id=?")
                .params(productId, id)
                .query((rs, row) -> new StoredImage(rs.getString(1), rs.getString(2), rs.getLong(3)))
                .optional();
    }

    public void confirm(UUID id) {
        db.sql("UPDATE product_images SET confirmed_at=now() WHERE id=? AND confirmed_at IS NULL")
                .param(id).update();
    }

    public List<ImageKey> findConfirmed(long productId) {
        return db.sql("""
                SELECT id, object_key FROM product_images
                WHERE product_id=? AND confirmed_at IS NOT NULL ORDER BY confirmed_at, id
                """).param(productId).query((rs, row) -> new ImageKey(rs.getObject(1, UUID.class), rs.getString(2))).list();
    }
}
