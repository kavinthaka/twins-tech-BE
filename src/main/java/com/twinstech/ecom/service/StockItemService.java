package com.twinstech.ecom.service;

import com.twinstech.ecom.dto.request.StockItemImagesRequest;
import com.twinstech.ecom.dto.request.StockItemRequest;
import com.twinstech.ecom.dto.response.StockItemResponse;

import java.util.List;

public interface StockItemService {
    StockItemResponse create(StockItemRequest request);
    List<StockItemResponse> list(Integer categoryId, int page, int size);
    StockItemResponse getById(Integer id);
    StockItemResponse update(Integer id, StockItemRequest request);
    StockItemResponse saveImages(Integer id, StockItemImagesRequest request);
    void delete(Integer id);
}
