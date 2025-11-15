package com.stalstore.api.bids;

import com.stalstore.api.lots.LotEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BidRepository extends JpaRepository<BidEntity, Long> {
    List<BidEntity> findByLotOrderByAmountDesc(LotEntity lot);

    Page<BidEntity> findByLotOrderByCreatedAtDesc(LotEntity lot, Pageable pageable);

    Optional<BidEntity> findFirstByLotOrderByAmountDesc(LotEntity lot);

    Optional<BidEntity> findByIdAndLotSellerId(Long id, Long sellerId);

    @Query("select coalesce(sum(b.amount),0) from BidEntity b where b.bidder.id = :bidderId and b.status = 'ACCEPTED'")
    BigDecimal sumAcceptedAmountByBidder(@Param("bidderId") Long bidderId);
}







