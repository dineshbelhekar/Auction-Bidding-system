package com.dinesh.Auction_Service.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class BidResponse {

    private Integer userId;

    private Integer auctionId;

    private BigDecimal amount;

    private LocalDateTime createdAt;

}
