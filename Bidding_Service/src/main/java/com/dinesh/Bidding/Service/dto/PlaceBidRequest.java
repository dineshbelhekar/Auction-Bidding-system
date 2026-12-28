package com.dinesh.Bidding.Service.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PlaceBidRequest {

    private Integer auctionId;

    private BigDecimal amount;
}
