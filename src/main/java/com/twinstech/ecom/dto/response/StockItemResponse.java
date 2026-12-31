package com.twinstech.ecom.dto.response;

import com.twinstech.ecom.enums.ItemCondition;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record StockItemResponse(
        Integer id,
        String sku,
        String name,
        String description,
        Integer categoryId,
        String categoryName,
        Integer brandId,
        String brandName,
        ItemCondition itemCondition,
        BigDecimal price,
        int qty,
        List<String> imageKeys,
        Map<String, Object> specifications,
        boolean active,
        Instant createdAt,
        Instant updatedAt,
        long version
) {
}
