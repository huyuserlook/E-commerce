package com.ecommerce.repository;

import com.ecommerce.entity.Product;
import com.ecommerce.entity.ProductStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductStatisticsRepository extends JpaRepository<ProductStatistics, Long> {
    Optional<ProductStatistics> findByProduct(Product product);

    @Query("SELECT ps FROM ProductStatistics ps JOIN FETCH ps.product ORDER BY ps.revenue DESC")
    List<ProductStatistics> findTopProductsByRevenue();

    @Query("SELECT ps FROM ProductStatistics ps JOIN FETCH ps.product ORDER BY ps.purchases DESC")
    List<ProductStatistics> findTopProductsByPurchases();
}
