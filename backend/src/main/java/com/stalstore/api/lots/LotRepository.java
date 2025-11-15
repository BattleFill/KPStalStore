package com.stalstore.api.lots;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface LotRepository extends JpaRepository<LotEntity, Long> {
    @Query("select l from LotEntity l where (:status is null or l.status = :status) and (:itemId is null or l.item.id = :itemId)")
    Page<LotEntity> search(@Param("status") String status,
                           @Param("itemId") Long itemId,
                           Pageable pageable);

    @Query("select l from LotEntity l where l.seller.id = :sellerId and (:status is null or l.status = :status)")
    Page<LotEntity> searchBySeller(@Param("sellerId") Long sellerId,
                                   @Param("status") String status,
                                   Pageable pageable);

    @Query("select count(l) from LotEntity l where l.seller.id = :sellerId")
    long countBySellerId(@Param("sellerId") Long sellerId);

    @Query("select count(l) from LotEntity l where l.seller.id = :sellerId and l.status = :status")
    long countBySellerIdAndStatus(@Param("sellerId") Long sellerId, @Param("status") String status);

    @Query("select coalesce(sum(l.priceFixed),0) from LotEntity l where l.seller.id = :sellerId and l.status = 'SOLD'")
    BigDecimal sumSoldTotalBySeller(@Param("sellerId") Long sellerId);
}





