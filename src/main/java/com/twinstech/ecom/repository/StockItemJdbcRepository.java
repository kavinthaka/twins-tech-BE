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
                SELECT item.id, item.sku, item.name, item.description,
                       item.category_id, category.name AS category_name,
                       item.brand_id, brand.name AS brand_name,
                       item.item_condition, item.price, item.qty, item.image_keys,
                       item.specifications, item.is_active, item.created_at,
                       item.updated_at, item.version
                FROM stock_items item
                JOIN categories category ON category.id = item.category_id
                LEFT JOIN brands brand ON brand.id = item.brand_id
                WHERE item.category_id = :categoryId
                  AND item.is_deleted = false
                ORDER BY item.name, item.sku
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
        Map<String, Object> specifications = objectMapper.readValue(json, new TypeReference<>() {
        });

        return new StockItemResponse(
                row.getInt("id"),
                row.getString("sku"),
                row.getString("name"),
                row.getString("description"),
                row.getInt("category_id"),
                row.getString("category_name"),
                row.getObject("brand_id", Integer.class),
                row.getString("brand_name"),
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
