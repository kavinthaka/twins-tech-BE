package com.twinstech.ecom.controller;

import com.twinstech.ecom.constants.CategoryMessages;
import com.twinstech.ecom.dto.request.CategoryRequest;
import com.twinstech.ecom.dto.response.CategoryResponse;
import com.twinstech.ecom.payload.PayloadResponse;
import com.twinstech.ecom.service.CategoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PayloadResponse<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        return PayloadResponse.created(CategoryMessages.CREATED, service.create(request));
    }

    @GetMapping
    public PayloadResponse<List<CategoryResponse>> list() {
        return PayloadResponse.success(CategoryMessages.LIST_RETRIEVED, service.list());
    }

    @GetMapping("/{id}")
    public PayloadResponse<CategoryResponse> getById(@PathVariable @Positive Integer id) {
        return PayloadResponse.success(CategoryMessages.RETRIEVED, service.getById(id));
    }

    @PutMapping("/{id}")
    public PayloadResponse<CategoryResponse> update(@PathVariable @Positive Integer id,
                                                 @Valid @RequestBody CategoryRequest request) {
        return PayloadResponse.success(CategoryMessages.UPDATED, service.update(id, request));
    }

    @DeleteMapping("/{id}")
    public PayloadResponse<Void> delete(@PathVariable @Positive Integer id) {
        service.delete(id);
        return PayloadResponse.success(CategoryMessages.DELETED, null);
    }
}
