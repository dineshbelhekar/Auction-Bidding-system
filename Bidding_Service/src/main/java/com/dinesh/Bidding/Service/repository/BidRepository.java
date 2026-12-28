package com.dinesh.Bidding.Service.repository;

import com.dinesh.Bidding.Service.entity.Bid;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BidRepository extends JpaRepository<Bid, Integer> {
    List<Bid> findByUserId(int i);


    List<Bid> findByAuctionId(int i);

    Optional<Bid> findTopByAuctionIdOrderByAmountDesc(Integer auctionId);
}
