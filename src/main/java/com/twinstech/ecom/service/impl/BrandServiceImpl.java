package com.twinstech.ecom.service.impl;

import com.twinstech.ecom.constants.BrandMessages;
import com.twinstech.ecom.dto.request.BrandRequest;
import com.twinstech.ecom.dto.response.BrandResponse;
import com.twinstech.ecom.entity.Brand;
import com.twinstech.ecom.exception.CommonException;
import com.twinstech.ecom.repository.BrandRepository;
import com.twinstech.ecom.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BrandServiceImpl implements BrandService {
    private final BrandRepository repository;

    @Override
    @Transactional
    public BrandResponse create(BrandRequest request) {
        return save(new Brand(), request);
    }

    @Override
    public List<BrandResponse> list() {
        return repository.findAll(Sort.by("name")).stream()
                .map(BrandServiceImpl::toResponse)
                .toList();
    }

    @Override
    public BrandResponse getById(Integer id) {
        return toResponse(findBrand(id));
    }

    @Override
    @Transactional
    public BrandResponse update(Integer id, BrandRequest request) {
        return save(findBrand(id), request);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Brand brand = findBrand(id);
        if (repository.isInUse(id)) {
            throw new CommonException(HttpStatus.CONFLICT.value(), BrandMessages.IN_USE);
        }
        repository.delete(brand);
    }

    private Brand findBrand(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new CommonException(HttpStatus.NOT_FOUND.value(), BrandMessages.NOT_FOUND));
    }

    private BrandResponse save(Brand brand, BrandRequest request) {
        brand.setName(request.name());
        try {
            return toResponse(repository.saveAndFlush(brand));
        } catch (DataIntegrityViolationException ex) {
            throw new CommonException(HttpStatus.CONFLICT.value(), BrandMessages.NAME_EXISTS);
        }
    }

    private static BrandResponse toResponse(Brand brand) {
        return new BrandResponse(brand.getId(), brand.getName());
    }
}
