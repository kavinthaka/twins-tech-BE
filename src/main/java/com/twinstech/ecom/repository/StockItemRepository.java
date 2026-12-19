package com.twinstech.ecom.repository;

import com.twinstech.ecom.entity.StockItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockItemRepository extends JpaRepository<StockItem, Integer> {
}
