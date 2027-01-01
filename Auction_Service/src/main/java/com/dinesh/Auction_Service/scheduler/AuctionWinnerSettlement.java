package com.dinesh.Auction_Service.scheduler;


import com.dinesh.Auction_Service.client.ClientHelper;
import com.dinesh.Auction_Service.dto.BidResponse;
import com.dinesh.Auction_Service.dto.FundsRequest;
import com.dinesh.Auction_Service.entity.AuctionSettlement;
import com.dinesh.Auction_Service.entity.Auctions;
import com.dinesh.Auction_Service.enums.SettlementStatus;
import com.dinesh.Auction_Service.service.AuctionService;
import com.dinesh.Auction_Service.service.AuctionSettlementService;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@EnableScheduling
public class AuctionWinnerSettlement {
    private final AuctionService auctionService;
    private final ClientHelper clientHelper;
    private final AuctionSettlementService settlementService;

    public AuctionWinnerSettlement(AuctionService auctionService,
                                   ClientHelper clientHelper,
                                   AuctionSettlementService settlementService){
        this.auctionService = auctionService;
        this.clientHelper = clientHelper;
        this.settlementService = settlementService;
    }

    @Scheduled(cron = "0 0/1 * * * ?")
    public void findAndSettleWinner(){
        List<Auctions> auctionsList = auctionService.findEndedAuction();


        if(auctionsList.isEmpty()){
            return;
        }

        Map<Integer, Integer> auctionSellerMap = auctionsList.stream()
                .collect(Collectors.toMap(
                        Auctions::getId,
                        Auctions::getSellerID
                ));

        List<BidResponse> bidClientList =
                clientHelper.getHighestBid(new ArrayList<>(auctionSellerMap.keySet()));

        for(BidResponse bidResponse : bidClientList){

            auctionService.declareWinner(bidResponse.getAuctionId());

            FundsRequest settleRequest = new FundsRequest();
            settleRequest.setAmount(bidResponse.getAmount());
            settleRequest.setUserId(bidResponse.getUserId());
            settleRequest.setReferenceId(UUID.randomUUID().toString());

            AuctionSettlement auctionSettlement = new AuctionSettlement();
            auctionSettlement.setAuctionId(bidResponse.getAuctionId());
            auctionSettlement.setWinnerId(bidResponse.getUserId());
            auctionSettlement.setStatus(SettlementStatus.NOTHING);
            auctionSettlement.setSellerId(auctionSellerMap.get(bidResponse.getAuctionId()));
            auctionSettlement.setWinningAmount(bidResponse.getAmount());

            try {
                auctionSettlement.setSettleReferenceId(settleRequest.getReferenceId());
                clientHelper.settle(settleRequest);
                auctionSettlement.setStatus(SettlementStatus.SETTLED);
            } catch (Exception e) {
                settlementService.saveAuctionSettlement(auctionSettlement);
                continue;
            }

            FundsRequest creditRequest = new FundsRequest();
            creditRequest.setAmount(bidResponse.getAmount());
            creditRequest.setUserId(auctionSellerMap.get(bidResponse.getAuctionId()));
            creditRequest.setReferenceId(UUID.randomUUID().toString());

            try{
                auctionSettlement.setCreditReferenceId(creditRequest.getReferenceId());
                clientHelper.credit(creditRequest);
                auctionSettlement.setStatus(SettlementStatus.COMPLETED);
            } catch (Exception e) {
                settlementService.saveAuctionSettlement(auctionSettlement);
                continue;
            }


            settlementService.saveAuctionSettlement(auctionSettlement);
        }

    }

}
