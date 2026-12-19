package com.twinstech.ecom.service;

import com.twinstech.ecom.dto.request.BrandRequest;
import com.twinstech.ecom.dto.response.BrandResponse;

import java.util.List;

public interface BrandService {
    BrandResponse   create(BrandRequest request);
    List<BrandResponse> list();
    BrandResponse getById(Integer id);
    BrandResponse update(Integer id, BrandRequest request);
    void delete(Integer id);
}
