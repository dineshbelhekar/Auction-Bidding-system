package com.dinesh.Bidding.Service.enums;

import lombok.Getter;

@Getter
public enum BidStatus {
    ACTIVE,
    OUTBID,
    WINNING,
    LOST,
    CANCELLED
}
