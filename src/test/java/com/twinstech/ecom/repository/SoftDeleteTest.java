package com.twinstech.ecom.repository;

import com.twinstech.ecom.dto.request.BrandRequest;
import com.twinstech.ecom.entity.Brand;
import com.twinstech.ecom.entity.Category;
import com.twinstech.ecom.entity.StockItem;
import com.twinstech.ecom.exception.CommonException;
import com.twinstech.ecom.service.BrandService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class SoftDeleteTest {
    @Autowired private EntityManager em;
    @Autowired private BrandRepository brands;
    @Autowired private CategoryRepository categories;
    @Autowired private BrandService service;

    @Test
    void rejectsBrandNamesThatDifferOnlyByCase() {
        String name = "Brand-" + UUID.randomUUID();
        service.create(new BrandRequest(name));

        assertThrows(CommonException.class,
                () -> service.create(new BrandRequest(name.toUpperCase())));
    }

    @Test
    void deletesPreserveRowsAndExcludeThemFromQueries() {
        String key = UUID.randomUUID().toString();
        Brand brand = new Brand();
        brand.setName(key);
        em.persist(brand);

        Category category = new Category();
        category.setName(key);
        category.setSlug(key);
        em.persist(category);

        StockItem item = new StockItem();
        item.setName(key);
        item.setSku(key);
        item.setCategory(category);
        item.setBrand(brand);
        item.setPrice(BigDecimal.ONE);
        item.setImageKeys(new String[]{key});
        em.persist(item);
        em.flush();
        assertTrue(brands.isInUse(brand.getId()));
        assertTrue(categories.isInUse(category.getId()));

        em.remove(item);
        em.flush();
        em.clear();
        assertNull(em.find(StockItem.class, item.getId()));
        assertFalse(brands.isInUse(brand.getId()));
        assertFalse(categories.isInUse(category.getId()));

        service.delete(brand.getId());
        em.remove(em.find(Category.class, category.getId()));
        em.flush();
        em.clear();
        assertNull(em.find(Category.class, category.getId()));
        assertTrue(brands.findById(brand.getId()).isEmpty());
        assertTrue(service.list().stream().noneMatch(b -> b.id().equals(brand.getId())));

        assertEquals(true, em.createNativeQuery("""
                select b.is_deleted and c.is_deleted and s.is_deleted
                from stock_items s
                join brands b on b.id = s.brand_id
                join categories c on c.id = s.category_id
                where s.id = ?1
                """).setParameter(1, item.getId()).getSingleResult());
    }
}
