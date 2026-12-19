package com.twinstech.ecom.controller;

import com.twinstech.ecom.constants.BrandMessages;
import com.twinstech.ecom.dto.request.BrandRequest;
import com.twinstech.ecom.dto.response.BrandResponse;
import com.twinstech.ecom.payload.PayloadResponse;
import com.twinstech.ecom.service.BrandService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
public class BrandController {
    private final BrandService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PayloadResponse<BrandResponse> create(@Valid @RequestBody BrandRequest request) {
        return PayloadResponse.created(BrandMessages.CREATED, service.create(request));
    }

    @GetMapping
    public PayloadResponse<List<BrandResponse>> list() {
        return PayloadResponse.success(BrandMessages.LIST_RETRIEVED, service.list());
    }

    @GetMapping("/{id}")
    public PayloadResponse<BrandResponse> getById(@PathVariable @Positive Integer id) {
        return PayloadResponse.success(BrandMessages.RETRIEVED, service.getById(id));
    }

    @PutMapping("/{id}")
    public PayloadResponse<BrandResponse> update(@PathVariable @Positive Integer id,
                                                 @Valid @RequestBody BrandRequest request) {
        return PayloadResponse.success(BrandMessages.UPDATED, service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public PayloadResponse<Void> delete(@PathVariable @Positive Integer id) {
        service.delete(id);
        return PayloadResponse.success(BrandMessages.DELETED, null);
    }
}
