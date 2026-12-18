package com.twinstech.ecom.controller;

import com.twinstech.ecom.dto.request.ImageUpload;
import com.twinstech.ecom.dto.response.ImageTicket;
import com.twinstech.ecom.dto.response.ProductImageResponse;
import com.twinstech.ecom.payload.PayloadResponse;
import com.twinstech.ecom.service.ProductImageService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products/{productId}/images")
public class ProductImageController {
    private final ProductImageService service;

    public ProductImageController(ProductImageService service) {
        this.service = service;
    }

    @PostMapping("/presign")
    public PayloadResponse<ImageTicket> presign(@PathVariable @Positive long productId,
                                                @Valid @RequestBody ImageUpload upload) {
        return PayloadResponse.success("Upload URL generated", service.presign(productId, upload));
    }

    @PostMapping("/presign/batch")
    public PayloadResponse<List<ImageTicket>> presignImages(@PathVariable @Positive long productId,
                                                            @RequestBody @Size(min = 1, max = 20) List<@NotNull @Valid ImageUpload> uploads) {
        return PayloadResponse.success("Upload URLs generated", service.presignImages(productId, uploads));
    }

    @PostMapping("/{id}/confirm")
    public PayloadResponse<ProductImageResponse> confirm(@PathVariable long productId,
                                                         @PathVariable UUID id) {
        return PayloadResponse.success("Image upload confirmed", service.confirm(productId, id));
    }

    @GetMapping
    public PayloadResponse<List<ProductImageResponse>> list(@PathVariable long productId) {
        return PayloadResponse.success("Product images retrieved", service.list(productId));
    }
}
