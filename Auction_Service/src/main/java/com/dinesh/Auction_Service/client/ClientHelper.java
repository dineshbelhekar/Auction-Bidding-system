package com.dinesh.Auction_Service.client;


import com.dinesh.Auction_Service.dto.BidResponse;
import com.dinesh.Auction_Service.dto.FundsRequest;
import com.dinesh.Auction_Service.exception.BidServiceException;
import com.dinesh.Auction_Service.exception.WalletServiceException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ClientHelper {

    private final BidClient bidClient;
    private final WalletClient walletClient;

    public ClientHelper (BidClient bidClient,
                         WalletClient walletClient){
        this.bidClient = bidClient;
        this.walletClient = walletClient;
    }

    public List<BidResponse> getHighestBid(List<Integer> auctionIds){
        ResponseEntity<List<BidResponse>> bidResponseList =
                bidClient.getHighestBid(auctionIds);

        if (bidResponseList.getBody() == null || bidResponseList.getBody().isEmpty()) {
            throw new BidServiceException("Bid Service returned an empty response");
        }

        return bidResponseList.getBody();
    }

    public void credit(FundsRequest fundsRequest){
        ResponseEntity<Void> walletResponse = walletClient.credit(fundsRequest);

        if(walletResponse.getStatusCode().isError()){
            throw new WalletServiceException("Wallet service is Down");
        }
    }

    public void settle(FundsRequest fundsRequest){
        ResponseEntity<Void> walletResponse = walletClient.settle(fundsRequest);

        if(walletResponse.getStatusCode().isError()){
            throw new WalletServiceException("Wallet service is Down");
        }
    }
}
