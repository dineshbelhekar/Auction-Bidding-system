package com.dinesh.Auction_Service.controller;

import com.dinesh.Auction_Service.dto.AuctionValidationResponse;
import com.dinesh.Auction_Service.service.AuctionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auction")
public class InternalAuctionController {

    private final AuctionService auctionService;

    public InternalAuctionController(AuctionService auctionService){
        this.auctionService = auctionService;
    }

    @GetMapping("/isvalid/{auctionId}")
    public ResponseEntity<AuctionValidationResponse> isValid(@PathVariable Integer auctionId){
       AuctionValidationResponse valid = auctionService.isValidAuction(auctionId);
       return new ResponseEntity<>(valid, HttpStatus.OK);
    }
}
