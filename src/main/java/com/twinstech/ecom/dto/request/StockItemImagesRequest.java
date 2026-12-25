package com.twinstech.ecom.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record StockItemImagesRequest(
        @NotNull @Size(min = 1, max = 5) List<@NotBlank String> imageKeys
) {
}
