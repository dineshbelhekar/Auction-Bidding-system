package com.dinesh.Bidding.Service.serviceTest;

import com.dinesh.Bidding.Service.client.AuctionClient;
import com.dinesh.Bidding.Service.client.WalletClient;
import com.dinesh.Bidding.Service.dto.AuctionValidationResponse;
import com.dinesh.Bidding.Service.dto.FundsRequest;
import com.dinesh.Bidding.Service.dto.PlaceBidRequest;
import com.dinesh.Bidding.Service.entity.Bid;
import com.dinesh.Bidding.Service.enums.BidStatus;
import com.dinesh.Bidding.Service.repository.BidRepository;
import com.dinesh.Bidding.Service.service.BidService;
import com.dinesh.Bidding.Service.service.RedisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BidServiceTest {

    @Mock
    private BidRepository bidRepository;

    @Mock
    private AuctionClient auctionClient;

    @Mock
    private RedisService redisService;

    @Mock
    private WalletClient walletClient;

    @InjectMocks
    private BidService bidService;

    private PlaceBidRequest bidRequest;
    private AuctionValidationResponse validation;
    private Bid bid;
    private FundsRequest fundsRequest;

    @BeforeEach
    void setUp() {
        bidRequest = new PlaceBidRequest();
        bidRequest.setAmount(BigDecimal.valueOf(110));
        bidRequest.setAuctionId(1);

        validation = new AuctionValidationResponse();
        validation.setBasePrice(BigDecimal.valueOf(100));
        validation.setIsValid(Boolean.TRUE);

        bid = new Bid();
        bid.setUserId(1);
        bid.setAmount(BigDecimal.valueOf(110));
        bid.setCreatedAt(LocalDateTime.now());
        bid.setId(1);
        bid.setStatus(BidStatus.ACTIVE);

        fundsRequest =  FundsRequest.builder()
                .userId(1)
                .referenceId("REF-123")
                .amount(BigDecimal.valueOf(110))
                .build();
    }

    @Test
    void placeBid_shouldPlaceBidSuccessfully(){
        when(auctionClient.isValid(1))
                .thenReturn(ResponseEntity.ok(validation));

        assertEquals(
                Boolean.TRUE,
                validation.getIsValid()
        );

        when(redisService.get("highestBid" + bidRequest.getAuctionId()))
                .thenReturn(BigDecimal.valueOf(105));


    }



}
