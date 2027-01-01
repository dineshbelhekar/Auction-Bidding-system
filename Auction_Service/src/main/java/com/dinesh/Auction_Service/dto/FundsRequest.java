package com.dinesh.Auction_Service.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class FundsRequest {

    private Integer userId;

    private BigDecimal amount;

    private String referenceId;

}
