package com.dinesh.Auction_Service.repository;

import com.dinesh.Auction_Service.entity.AuctionSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuctionSettlementRepository extends JpaRepository<AuctionSettlement, Integer> {

}
