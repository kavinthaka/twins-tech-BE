package com.twinstech.ecom.repository;

import com.twinstech.ecom.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BrandRepository extends JpaRepository<Brand, Integer> {
    @Query("select count(s) > 0 from StockItem s where s.brand.id = :id")
    boolean isInUse(Integer id);
}
