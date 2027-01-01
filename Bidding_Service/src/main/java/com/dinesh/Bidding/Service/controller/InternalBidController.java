package com.dinesh.Bidding.Service.controller;

import com.dinesh.Bidding.Service.dto.BidResponse;
import com.dinesh.Bidding.Service.service.BidService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bid")
public class InternalBidController {

    private final BidService bidService;

    public InternalBidController(BidService bidService){
        this.bidService = bidService;
    }

    @PostMapping("/highestbid")
    public List<BidResponse> getHighestBid(@RequestBody List<Integer> auctionids){
        return bidService.getAuctionsHighestBidList(auctionids);
    }


}
