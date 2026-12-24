package com.twinstech.ecom.repository;

import com.twinstech.ecom.dto.response.StockItemResponse;
import com.twinstech.ecom.enums.ItemCondition;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class StockItemJdbcRepository {
    private final NamedParameterJdbcTemplate namedJdbcTemplate;
    private final ObjectMapper objectMapper;

    public List<StockItemResponse> findByCategoryId(Integer categoryId, int limit, long offset) {
        String sql = """
                SELECT id, sku, name, description, category_id, brand_id, item_condition,
                       price, qty, image_keys, specifications, is_active, created_at, updated_at, version
                FROM stock_items
                WHERE category_id = :categoryId
                  AND is_deleted = false
                ORDER BY name, sku
                LIMIT :limit OFFSET :offset
                """;

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("categoryId", categoryId);
        parameters.put("limit", limit);
        parameters.put("offset", offset);
        return namedJdbcTemplate.query(sql, parameters, this::mapStockItem);
    }

    private StockItemResponse mapStockItem(ResultSet row, int rowNumber) throws SQLException {
        String[] imageKeys = (String[]) row.getArray("image_keys").getArray();
        String json = row.getString("specifications");
        Map<String, Object> specifications = objectMapper.readValue(json, new TypeReference<>() {});

        return new StockItemResponse(
                row.getInt("id"),
                row.getString("sku"),
                row.getString("name"),
                row.getString("description"),
                row.getInt("category_id"),
                row.getObject("brand_id", Integer.class),
                ItemCondition.valueOf(row.getString("item_condition")),
                row.getBigDecimal("price"),
                row.getInt("qty"),
                List.of(imageKeys),
                specifications,
                row.getBoolean("is_active"),
                row.getTimestamp("created_at").toInstant(),
                row.getTimestamp("updated_at").toInstant(),
                row.getLong("version")
        );
    }
}
