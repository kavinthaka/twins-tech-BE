package com.twinstech.ecom.controller;

import com.twinstech.ecom.constants.StockItemMessages;
import com.twinstech.ecom.dto.request.ImageUpload;
import com.twinstech.ecom.dto.request.StockItemImagesRequest;
import com.twinstech.ecom.dto.request.StockItemRequest;
import com.twinstech.ecom.dto.response.ImageTicket;
import com.twinstech.ecom.dto.response.StockItemResponse;
import com.twinstech.ecom.payload.PayloadResponse;
import com.twinstech.ecom.service.ProductImageService;
import com.twinstech.ecom.service.StockItemService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-items")
@RequiredArgsConstructor
public class StockItemController {
    private final StockItemService service;
    private final ProductImageService imageService;

    @PostMapping("/{id}/images/presign/batch")
    public PayloadResponse<List<ImageTicket>> presignImages(
            @PathVariable @Positive Integer id,
            @RequestBody @Size(min = 1, max = 5) List<@NotNull @Valid ImageUpload> uploads) {
        service.getById(id);
        List<ImageTicket> tickets = imageService.presignStockItemImages(id, uploads);
        return PayloadResponse.success(StockItemMessages.UPLOAD_URLS_CREATED, tickets);
    }

    @PutMapping("/{id}/images")
    public PayloadResponse<StockItemResponse> saveImages(@PathVariable @Positive Integer id,
                                                         @Valid @RequestBody StockItemImagesRequest request) {
        return PayloadResponse.success(StockItemMessages.IMAGES_SAVED, service.saveImages(id, request));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PayloadResponse<StockItemResponse> create(@Valid @RequestBody StockItemRequest request) {
        return PayloadResponse.created(StockItemMessages.CREATED, service.create(request));
    }

    @GetMapping
    public PayloadResponse<List<StockItemResponse>> list(
            @RequestParam(required = false) @Positive Integer categoryId,
            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
            @RequestParam(defaultValue = "20") @Positive @Max(100) int size) {
        List<StockItemResponse> items = service.list(categoryId, page, size);
        return PayloadResponse.success(StockItemMessages.LIST_RETRIEVED, items);
    }

    @GetMapping("/{id}")
    public PayloadResponse<StockItemResponse> getById(@PathVariable @Positive Integer id) {
        return PayloadResponse.success(StockItemMessages.RETRIEVED, service.getById(id));
    }

    @PutMapping("/{id}")
    public PayloadResponse<StockItemResponse> update(@PathVariable @Positive Integer id,
                                                 @Valid @RequestBody StockItemRequest request) {
        return PayloadResponse.success(StockItemMessages.UPDATED, service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public PayloadResponse<Void> delete(@PathVariable @Positive Integer id) {
        service.delete(id);
        return PayloadResponse.success(StockItemMessages.DELETED, null);
    }
}
