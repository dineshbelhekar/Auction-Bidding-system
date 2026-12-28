package com.dinesh.Bidding.Service.controller;

import com.dinesh.Bidding.Service.dto.BidResponse;
import com.dinesh.Bidding.Service.dto.PlaceBidRequest;
import com.dinesh.Bidding.Service.service.BidService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bid")
public class BidController {

    private final BidService bidService;

    public BidController(BidService bidService) {
        this.bidService = bidService;
    }

    @PostMapping("/place")
    public ResponseEntity<BidResponse> placeBid(@RequestBody PlaceBidRequest placeBid) {
        BidResponse response = bidService.placeNewBid(placeBid);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{bidId}")
    public ResponseEntity<BidResponse> getBid(@PathVariable Integer bidId){
        BidResponse response = bidService.getBidById(bidId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/my")
    public ResponseEntity<List<BidResponse>> getMyBid(){
        List<BidResponse> responses = bidService.getMyBids();
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    @GetMapping("/auction/{auctionID}")
    public ResponseEntity<List<BidResponse>> getAuctionBids(@PathVariable Integer auctionId){
        List<BidResponse> responses = bidService.getAuctionBids(auctionId);
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

}
