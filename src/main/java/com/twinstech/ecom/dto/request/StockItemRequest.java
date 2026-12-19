package com.twinstech.ecom.dto.request;

import com.twinstech.ecom.enums.ItemCondition;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record StockItemRequest(
        @NotBlank @Size(max = 50) String sku,
        @NotBlank @Size(max = 150) String name,
        String description,
        @NotNull @Positive Integer categoryId,
        @Positive Integer brandId,
        ItemCondition itemCondition,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal price,
        @PositiveOrZero Integer qty,
        @NotNull @Size(min = 1, max = 5) List<@NotBlank String> imageKeys,
        Map<String, Object> specifications,
        Boolean active,
        @PositiveOrZero Long version
) {
    public StockItemRequest {
        if (sku != null) {
            sku = sku.strip();
        }
        if (name != null) {
            name = name.strip();
        }

        if (description == null) {
            description = "";
        }
        if (itemCondition == null) {
            itemCondition = ItemCondition.NEW;
        }
        if (qty == null) {
            qty = 0;
        }
        if (specifications == null) {
            specifications = Map.of();
        }
        if (active == null) {
            active = true;
        }
    }
}
