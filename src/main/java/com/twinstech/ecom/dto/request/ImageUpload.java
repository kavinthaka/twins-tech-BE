package com.twinstech.ecom.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ImageUpload(@NotBlank String contentType, @Min(1) @Max(5242880) long bytes) {}
