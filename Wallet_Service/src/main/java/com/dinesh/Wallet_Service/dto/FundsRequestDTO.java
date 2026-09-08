package com.dinesh.Wallet_Service.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class FundsRequestDTO {

    private Integer userId;

    private BigDecimal amount;

    private String referenceId;
}
