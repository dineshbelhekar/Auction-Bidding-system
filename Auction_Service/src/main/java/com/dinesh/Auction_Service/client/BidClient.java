package com.dinesh.Auction_Service.client;


import com.dinesh.Auction_Service.dto.BidResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "bidding-service")
public interface BidClient {

    @PostMapping("/bid/highestbid")
    ResponseEntity<List<BidResponse>> getHighestBid(@RequestBody List<Integer> auctionIds);
}


