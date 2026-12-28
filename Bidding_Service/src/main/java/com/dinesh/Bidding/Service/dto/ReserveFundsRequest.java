package com.dinesh.Bidding.Service.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ReserveFundsRequest {

    private Integer userId;

    private BigDecimal amount;

    private String referenceID;
}
