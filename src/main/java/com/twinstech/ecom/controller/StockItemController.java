package com.twinstech.ecom.controller;

import com.twinstech.ecom.constants.StockItemMessages;
import com.twinstech.ecom.dto.request.StockItemRequest;
import com.twinstech.ecom.dto.response.StockItemResponse;
import com.twinstech.ecom.payload.PayloadResponse;
import com.twinstech.ecom.service.StockItemService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-items")
@RequiredArgsConstructor
public class StockItemController {
    private final StockItemService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PayloadResponse<StockItemResponse> create(@Valid @RequestBody StockItemRequest request) {
        return PayloadResponse.created(StockItemMessages.CREATED, service.create(request));
    }

    @GetMapping
    public PayloadResponse<List<StockItemResponse>> list() {
        return PayloadResponse.success(StockItemMessages.LIST_RETRIEVED, service.list());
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
