package com.twinstech.ecom.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @Positive Integer parentId,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 150) String slug,
        @PositiveOrZero Integer displayOrder,
        Boolean active
) {
    public CategoryRequest {
        name = name == null ? null : name.strip();
        slug = slug == null ? null : slug.strip();
        displayOrder = displayOrder == null ? 1000 : displayOrder;
        active = active == null || active;
    }
}
