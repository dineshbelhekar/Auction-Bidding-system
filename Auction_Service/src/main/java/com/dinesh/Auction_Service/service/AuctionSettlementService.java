package com.dinesh.Auction_Service.service;

import com.dinesh.Auction_Service.entity.AuctionSettlement;
import com.dinesh.Auction_Service.repository.AuctionSettlementRepository;
import org.springframework.stereotype.Service;

@Service
public class AuctionSettlementService {

    private final AuctionSettlementRepository settlementRepository;

    public AuctionSettlementService (AuctionSettlementRepository settlementRepository) {
        this.settlementRepository = settlementRepository;

    }

    public void saveAuctionSettlement(AuctionSettlement auctionSettlement){
        settlementRepository.save(auctionSettlement);
    }
}
