package com.dinesh.Wallet_Service.enums;

import lombok.Getter;

@Getter
public enum TransactionType {

    DEPOSIT,
    WITHDRAWAL,
    RESERVE,
    RELEASE,
    SETTLEMENT,
    REFUND
}
