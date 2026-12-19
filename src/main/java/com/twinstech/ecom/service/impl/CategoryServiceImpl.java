package com.twinstech.ecom.service.impl;

import com.twinstech.ecom.constants.CategoryMessages;
import com.twinstech.ecom.dto.request.CategoryRequest;
import com.twinstech.ecom.dto.response.CategoryResponse;
import com.twinstech.ecom.entity.Category;
import com.twinstech.ecom.exception.CommonException;
import com.twinstech.ecom.repository.CategoryRepository;
import com.twinstech.ecom.service.CategoryService;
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
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository repository;

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        return save(new Category(), request);
    }

    @Override
    public List<CategoryResponse> list() {
        return repository.findAll(Sort.by("displayOrder", "name")).stream()
                .map(CategoryServiceImpl::toResponse)
                .toList();
    }

    @Override
    public CategoryResponse getById(Integer id) {
        return toResponse(findCategory(id));
    }

    @Override
    @Transactional
    public CategoryResponse update(Integer id, CategoryRequest request) {
        return save(findCategory(id), request);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Category category = findCategory(id);
        if (repository.existsByParentId(id)) {
            throw new CommonException(HttpStatus.CONFLICT.value(), CategoryMessages.HAS_CHILDREN);
        }
        if (repository.isInUse(id)) {
            throw new CommonException(HttpStatus.CONFLICT.value(), CategoryMessages.IN_USE);
        }
        repository.delete(category);
    }

    private Category findCategory(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new CommonException(HttpStatus.NOT_FOUND.value(), CategoryMessages.NOT_FOUND));
    }

    private CategoryResponse save(Category category, CategoryRequest request) {
        category.setParent(resolveParent(category, request.parentId()));
        category.setName(request.name());
        category.setSlug(request.slug());
        category.setDisplayOrder(request.displayOrder());
        category.setActive(request.active());
        try {
            return toResponse(repository.saveAndFlush(category));
        } catch (DataIntegrityViolationException ex) {
            throw new CommonException(HttpStatus.CONFLICT.value(), CategoryMessages.DUPLICATE);
        }
    }

    private Category resolveParent(Category category, Integer parentId) {
        if (parentId == null) {
            return null;
        }
        Category parent = repository.findById(parentId)
                .orElseThrow(() -> new CommonException(HttpStatus.NOT_FOUND.value(), CategoryMessages.PARENT_NOT_FOUND));
        for (Category ancestor = parent; ancestor != null; ancestor = ancestor.getParent()) {
            if (ancestor.getId().equals(category.getId())) {
                throw new CommonException(CategoryMessages.CYCLE);
            }
        }
        return parent;
    }

    private static CategoryResponse toResponse(Category category) {
        Integer parentId = category.getParent() == null ? null : category.getParent().getId();
        return new CategoryResponse(category.getId(), parentId, category.getName(), category.getSlug(),
                category.getDisplayOrder(), category.isActive());
    }
}
