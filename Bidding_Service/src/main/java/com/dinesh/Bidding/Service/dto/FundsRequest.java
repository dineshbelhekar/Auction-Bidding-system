package com.dinesh.Bidding.Service.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;


@Getter
@Setter
@Builder
public class FundsRequest {

    private Integer userId;

    private BigDecimal amount;

    private String referenceId;
}
