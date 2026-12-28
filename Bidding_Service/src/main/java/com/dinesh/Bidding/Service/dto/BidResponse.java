package com.dinesh.Bidding.Service.dto;

import com.dinesh.Bidding.Service.enums.BidStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class BidResponse {

    private Integer bidId;

    private Integer auctionId;

    private BigDecimal amount;

    private BidStatus status;

    private LocalDateTime createdAt;

}
