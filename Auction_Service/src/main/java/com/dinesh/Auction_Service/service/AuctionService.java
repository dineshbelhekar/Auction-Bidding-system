package com.dinesh.Auction_Service.service;

import com.dinesh.Auction_Service.dto.AuctionValidationResponse;
import com.dinesh.Auction_Service.entity.AuctionRegistration;
import com.dinesh.Auction_Service.entity.Auctions;
import com.dinesh.Auction_Service.entity.Product;
import com.dinesh.Auction_Service.exception.AuctionException;
import com.dinesh.Auction_Service.repository.AuctionRegistrationRepository;
import com.dinesh.Auction_Service.repository.AuctionRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AuctionService {

    private final AuctionRepository auctionRepository;
    private final ProductService productService;
    private final AuctionRegistrationRepository registrationRepository;

    public AuctionService(AuctionRepository auctionRepository,
                          ProductService productService,
                          AuctionRegistrationRepository registrationRepository){
        this.auctionRepository = auctionRepository;
        this.productService = productService;
        this.registrationRepository = registrationRepository;
    }

    private Integer getUserId(){
         Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();
         return Integer.parseInt((String) auth.getPrincipal());
    }


    @Transactional
    public void saveNewAuction(Integer id, Auctions auction) {
        try {
            Product product = productService.getById(id);
            auction.setProduct(product);
            auction.setSellerID(product.getSellerId());
            auctionRepository.save(auction);
        } catch (AuctionException ex){
            throw new AuctionException("failed to create auction");
        }
    }

    @Transactional
    public void deleteAuction(Integer id) {
        try{
            auctionRepository.deleteById(id);
        } catch (AuctionException e) {
            throw new AuctionException("auction is not deleted");
        }
    }

    public List<Auctions> getAuctionBySellerId() {
        try {
            Integer userid = getUserId();
            return auctionRepository.findAllBysellerID(userid);
        } catch (AuctionException ex){
            throw new AuctionException("auction not found");
        }
    }

    public AuctionValidationResponse isValidAuction(Integer auctionID) {
        Optional<Auctions> optionalAuction = auctionRepository.findById(auctionID);

        AuctionValidationResponse response = new AuctionValidationResponse();
        response.setIsValid(Boolean.FALSE);
        response.setBasePrice(null);
        if(optionalAuction.isEmpty()){
            return response;
        }
        Auctions auction = optionalAuction.get();
        LocalDateTime now = LocalDateTime.now();

        // check start and end time of an optionalAuction
         if(!now.isBefore(auction.getStartTime())
                && now.isBefore(auction.getEndTime())){
             response.setBasePrice(auction.getBasePrice());
             response.setIsValid(Boolean.TRUE);
         }
        return response;
    }

    public void registerAuction(int auctionid) {
        Auctions auction = auctionRepository.findById(auctionid)
                .orElseThrow(() -> new AuctionException("Auction not found")
                );

        LocalDateTime now = LocalDateTime.now();

        // check start and end time of an optionalAuction
        if(!now.isBefore(auction.getEndTime())){
            throw new AuctionException("Auction Registration ended");
        }

        AuctionRegistration auctionRegistration = new AuctionRegistration();
        auctionRegistration.setUserId(getUserId());
        auctionRegistration.setAuctions(auction);
        auctionRegistration.setRegisteredAt(now);
        registrationRepository.save(auctionRegistration);
    }

    public List<Auctions> findEndedAuction() {
        return auctionRepository.findByEndTimeBeforeAndWinnerDeclaredFalse(LocalDateTime.now());
    }

    @Transactional
    public void declareWinner(Integer auctionId) {
        auctionRepository.updateWinnerDeclared(auctionId);
    }
}
