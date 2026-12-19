package com.twinstech.ecom.service;

import com.twinstech.ecom.dto.request.CategoryRequest;
import com.twinstech.ecom.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse create(CategoryRequest request);
    List<CategoryResponse> list();
    CategoryResponse getById(Integer id);
    CategoryResponse update(Integer id, CategoryRequest request);
    void delete(Integer id);
}
