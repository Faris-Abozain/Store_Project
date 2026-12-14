package com.store.repository;

import com.store.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    interface CategoryStats {
        Long getCategoryId();

        long getProductCount();

        long getTotalStockValue();
    }

    boolean existsByNameIgnoreCase(String name);

    boolean existsByCategoryId(Long categoryId);

    boolean existsBySupplierId(Long supplierId);

    List<Product> findByCategoryId(Long categoryId);

    List<Product> findBySupplierId(Long supplierId);

    @Query("""
            select p.category.id as categoryId,
                   count(p) as productCount,
                   coalesce(sum(cast(p.price as long) * p.stock), 0) as totalStockValue
            from Product p
            group by p.category.id
            """)
    List<CategoryStats> findAllCategoryStats();

    @Query("""
            select p.category.id as categoryId,
                   count(p) as productCount,
                   coalesce(sum(cast(p.price as long) * p.stock), 0) as totalStockValue
            from Product p
            where p.category.id = :categoryId
            group by p.category.id
            """)
    CategoryStats findCategoryStatsByCategoryId(@Param("categoryId") Long categoryId);
}
