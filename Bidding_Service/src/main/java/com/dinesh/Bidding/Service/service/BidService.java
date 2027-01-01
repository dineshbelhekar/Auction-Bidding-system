package com.dinesh.Bidding.Service.service;

import com.dinesh.Bidding.Service.client.AuctionClient;
import com.dinesh.Bidding.Service.client.WalletClient;
import com.dinesh.Bidding.Service.dto.AuctionValidationResponse;
import com.dinesh.Bidding.Service.dto.BidResponse;
import com.dinesh.Bidding.Service.dto.FundsRequest;
import com.dinesh.Bidding.Service.dto.PlaceBidRequest;
import com.dinesh.Bidding.Service.entity.Bid;
import com.dinesh.Bidding.Service.enums.BidStatus;
import com.dinesh.Bidding.Service.exception.InvalidAuctionException;
import com.dinesh.Bidding.Service.exception.InvalidBidException;
import com.dinesh.Bidding.Service.repository.BidRepository;
import feign.FeignException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BidService {

    private final BidRepository bidRepository;
    private final AuctionClient auctionClient;
    private final RedisService redisService;
    private final WalletClient walletClient;


    public BidService(BidRepository bidRepository,
                      AuctionClient auctionClient,
                      RedisService redisService,
                      WalletClient walletClient){
        this.bidRepository = bidRepository;
        this.auctionClient = auctionClient;
        this.redisService = redisService;
        this.walletClient = walletClient;
    }

    private String generateReferenceID(){
        return UUID.randomUUID().toString();
    }

    private Integer getLoggedInUserId(){
        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        String id = (String) auth.getPrincipal();
        return Integer.parseInt(id);
    }

    @Transactional
    public BidResponse placeNewBid(PlaceBidRequest placeBid) {
        // check auction is valid or not from auction service
        ResponseEntity<AuctionValidationResponse> valid = auctionClient.isValid(placeBid.getAuctionId());
        if(Boolean.FALSE.equals(valid.getBody().getIsValid())){
            throw new InvalidAuctionException("invalid auction ");
        }

        // check for valid bid current bid amount should greater than the highest bid
         BigDecimal highestBid = (BigDecimal) redisService.get("highestBid" + placeBid.getAuctionId());
        if (highestBid == null){
            Optional<Bid> optionalBid = bidRepository.findTopByAuctionIdOrderByAmountDesc(placeBid.getAuctionId());
            if(optionalBid.isEmpty()){
                if(placeBid.getAmount().compareTo(valid.getBody().getBasePrice()) < 0){
                    throw new InvalidBidException("Bid is Invalid check BasePrice ");
                }
            } else{
                highestBid = optionalBid.get().getAmount();

                if (placeBid.getAmount().compareTo(highestBid) <= 0) {
                    throw new InvalidBidException(
                            "Bid must be higher than highest bid");
                }
            }
        } else {
            if(placeBid.getAmount().compareTo(highestBid) <= 0){
                throw  new InvalidBidException("Bid must be higher than highest bid");
            }
        }

        Bid bid = new Bid();
        bid.setAmount(placeBid.getAmount());
        bid.setAuctionId(placeBid.getAuctionId());
        bid.setStatus(BidStatus.ACTIVE);
        Integer userId = getLoggedInUserId();
        bid.setUserId(userId);
        // send request for money reservation it checks sufficient highestBid
        try{
            FundsRequest request = FundsRequest.builder()
                    .amount(placeBid.getAmount())
                    .userId(userId)
                    .referenceId(generateReferenceID())
                    .build();

            ResponseEntity<Void> response = walletClient.reserve(request);
        } catch (FeignException.BadRequest badRequest){
            throw new InvalidBidException("Check bank balance");
        }
        bidRepository.save(bid);
        // save the highest bid in redis
        redisService.save("highestBid" + placeBid.getAuctionId(),placeBid.getAmount());
        // push the update on kafka
        BidResponse response = new BidResponse();
        response.setBidId(bid.getId());
        response.setAmount(bid.getAmount());
        response.setAuctionId(bid.getAuctionId());
        response.setCreatedAt(bid.getCreatedAt());

        return response;
    }


    public BidResponse getBidById(Integer bidId) {
        Bid bid = bidRepository.findById(bidId).
                orElseThrow(() ->
                         new RuntimeException("bid Not found")
                );
        BidResponse response = new BidResponse();

        response.setBidId(bid.getId());
        response.setAmount(bid.getAmount());
        response.setAuctionId(bid.getAuctionId());
        response.setCreatedAt(bid.getCreatedAt());
        return response;
    }

    private BidResponse mapToResponse(Bid bid){
        BidResponse response = new BidResponse();

        response.setBidId(bid.getId());
        response.setAuctionId(bid.getAuctionId());
        response.setAmount(bid.getAmount());
        response.setCreatedAt(bid.getCreatedAt());

        return response;
    }

    public List<BidResponse> getMyBids() {
        List<Bid> bids = bidRepository.findByUserId(1);
        return bids.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<BidResponse> getAuctionBids(Integer auctionId) {
        List<Bid> bids = bidRepository.findByAuctionId(auctionId);
        return bids.stream()
                .map(this::mapToResponse)
                .toList();
    }


    public BidResponse getAuctionHighestBids(Integer auctionid) {

            Optional<Bid> optional = bidRepository.findTopByAuctionIdOrderByAmountDesc(auctionid);

            if(optional.isEmpty()){
                return null;
            }
            Bid bid = optional.get();

            BidResponse response = new BidResponse();

            response.setBidId(bid.getUserId());
            response.setAuctionId(bid.getAuctionId());
            response.setCreatedAt(bid.getCreatedAt());
            response.setAmount(bid.getAmount());

            return response;
    }

    public List<BidResponse> getAuctionsHighestBidList(List<Integer> auctionids) {

        List<BidResponse> bidResponsesList = new ArrayList<>();
        for(Integer id: auctionids){
            BidResponse bid = getAuctionHighestBids(id);
            if(bid == null){
                continue;
            }
            bidResponsesList.add(bid);
        }
        return bidResponsesList;
    }
}
