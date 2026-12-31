package com.twinstech.ecom.service.impl;

import com.twinstech.ecom.constants.BrandMessages;
import com.twinstech.ecom.constants.CategoryMessages;
import com.twinstech.ecom.constants.StockItemMessages;
import com.twinstech.ecom.dto.request.StockItemImagesRequest;
import com.twinstech.ecom.dto.request.StockItemRequest;
import com.twinstech.ecom.dto.response.StockItemResponse;
import com.twinstech.ecom.entity.Brand;
import com.twinstech.ecom.entity.Category;
import com.twinstech.ecom.entity.StockItem;
import com.twinstech.ecom.exception.CommonException;
import com.twinstech.ecom.repository.BrandRepository;
import com.twinstech.ecom.repository.CategoryRepository;
import com.twinstech.ecom.repository.StockItemJdbcRepository;
import com.twinstech.ecom.repository.StockItemRepository;
import com.twinstech.ecom.service.ProductImageService;
import com.twinstech.ecom.service.StockItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockItemServiceImpl implements StockItemService {
    private static final String UNIQUE_VIOLATION = "23505";

    private final StockItemRepository repository;
    private final StockItemJdbcRepository stockItemJdbcRepository;
    private final CategoryRepository categories;
    private final BrandRepository brands;

    @Override
    @Transactional
    public StockItemResponse create(StockItemRequest request) {
        return save(new StockItem(), request);
    }

    @Override
    public List<StockItemResponse> list(Integer categoryId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("name", "sku"));
        if (categoryId != null) {
            return stockItemJdbcRepository.findByCategoryId(categoryId, size, pageRequest.getOffset());
        }

        List<StockItem> items = repository.findAll(pageRequest).getContent();
        List<StockItemResponse> responses = new ArrayList<>();

        for (StockItem item : items) {
            responses.add(toResponse(item));
        }
        return responses;
    }

    @Override
    public StockItemResponse getById(Integer id) {
        return toResponse(findItem(id));
    }

    @Override
    @Transactional
    public StockItemResponse update(Integer id, StockItemRequest request) {
        StockItem item = findItem(id);
        if (request.version() != null && request.version() != item.getVersion()) {
            throw new CommonException(HttpStatus.CONFLICT.value(), StockItemMessages.STALE);
        }
        return save(item, request);
    }

    @Override
    @Transactional
    public StockItemResponse saveImages(Integer id, StockItemImagesRequest request) {
        StockItem item = findItem(id);
        String prefix = ProductImageService.STOCK_ITEM_IMAGE_FOLDER + id + "/";
        for (String imageKey : request.imageKeys()) {
            if (!imageKey.startsWith(prefix)) {
                throw new CommonException(HttpStatus.BAD_REQUEST.value(), StockItemMessages.INVALID_IMAGE_KEY);
            }
        }

        item.setImageKeys(request.imageKeys().toArray(new String[0]));
        try {
            StockItem savedItem = repository.saveAndFlush(item);
            return toResponse(savedItem);
        } catch (OptimisticLockingFailureException ex) {
            throw new CommonException(HttpStatus.CONFLICT.value(), StockItemMessages.STALE);
        }
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        StockItem item = findItem(id);
        try {
            repository.delete(item);
            repository.flush();
        } catch (OptimisticLockingFailureException ex) {
            throw new CommonException(HttpStatus.CONFLICT.value(), StockItemMessages.STALE);
        }
    }

    private StockItem findItem(Integer id) {
        StockItem item = repository.findById(id).orElse(null);
        if (item == null) {
            throw new CommonException(HttpStatus.NOT_FOUND.value(), StockItemMessages.NOT_FOUND);
        }
        return item;
    }

    private StockItemResponse save(StockItem item, StockItemRequest request) {
        Category category = categories.findById(request.categoryId()).orElse(null);
        if (category == null) {
            throw new CommonException(HttpStatus.NOT_FOUND.value(), CategoryMessages.NOT_FOUND);
        }

        Brand brand = null;
        if (request.brandId() != null) {
            brand = brands.findById(request.brandId()).orElse(null);
            if (brand == null) {
                throw new CommonException(HttpStatus.NOT_FOUND.value(), BrandMessages.NOT_FOUND);
            }
        }

        item.setCategory(category);
        item.setBrand(brand);
        item.setSku(request.sku());
        item.setName(request.name());
        item.setDescription(request.description());
        item.setItemCondition(request.itemCondition());
        item.setPrice(request.price());
        item.setQty(request.qty());
        item.setSpecifications(request.specifications());
        item.setActive(request.active());

        try {
            StockItem savedItem = repository.saveAndFlush(item);
            return toResponse(savedItem);
        } catch (DataIntegrityViolationException ex) {
            Throwable cause = ex.getMostSpecificCause();
            if (cause instanceof SQLException sql && UNIQUE_VIOLATION.equals(sql.getSQLState())) {
                throw new CommonException(HttpStatus.CONFLICT.value(), StockItemMessages.DUPLICATE_SKU);
            }
            throw ex;
        } catch (OptimisticLockingFailureException ex) {
            throw new CommonException(HttpStatus.CONFLICT.value(), StockItemMessages.STALE);
        }
    }

    private static StockItemResponse toResponse(StockItem item) {
        Integer brandId = null;
        String brandName = null;
        if (item.getBrand() != null) {
            brandId = item.getBrand().getId();
            brandName = item.getBrand().getName();
        }

        return new StockItemResponse(
                item.getId(),
                item.getSku(),
                item.getName(),
                item.getDescription(),
                item.getCategory().getId(),
                item.getCategory().getName(),
                brandId,
                brandName,
                item.getItemCondition(),
                item.getPrice(),
                item.getQty(),
                List.of(item.getImageKeys()),
                item.getSpecifications(),
                item.isActive(),
                item.getCreatedAt(),
                item.getUpdatedAt(),
                item.getVersion()
        );
    }
}
