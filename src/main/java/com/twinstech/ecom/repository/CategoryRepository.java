package com.twinstech.ecom.repository;

import com.twinstech.ecom.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    boolean existsByParentId(Integer parentId);

    @Query("select count(s) > 0 from StockItem s where s.category.id = :id")
    boolean isInUse(Integer id);
}
