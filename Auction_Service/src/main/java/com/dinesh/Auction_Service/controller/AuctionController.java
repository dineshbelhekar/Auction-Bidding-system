package com.dinesh.Auction_Service.controller;

import com.dinesh.Auction_Service.entity.Auctions;
import com.dinesh.Auction_Service.service.AuctionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auction")
public class AuctionController {

    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService){
        this.auctionService = auctionService;
    }

    @PostMapping("/create/{id}")
    public ResponseEntity<Void> createAuction(
            @RequestBody Auctions auction,
            @PathVariable Integer id){
        auctionService.saveNewAuction(id,auction);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteAuction(@PathVariable Integer id){
        auctionService.deleteAuction(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/getall")
    public ResponseEntity<List<Auctions>> getAuctions(){
        List<Auctions> list = auctionService.getAuctionBySellerId();
        return new ResponseEntity<>(list, HttpStatus.FOUND);
    }

    @PostMapping("/register/{auctionid}")
    public ResponseEntity<Void> register(@PathVariable int auctionid){
        auctionService.registerAuction(auctionid);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
