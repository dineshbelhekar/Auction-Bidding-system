package com.dinesh.Auction_Service.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class AuctionValidationResponse {

    private Boolean isValid;

    private BigDecimal basePrice;


}
