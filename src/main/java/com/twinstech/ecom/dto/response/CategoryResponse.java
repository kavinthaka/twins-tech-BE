package com.twinstech.ecom.dto.response;

public record CategoryResponse(
        Integer id,
        Integer parentId,
        String name,
        String slug,
        int displayOrder,
        boolean active
) {
}
