package com.dinesh.Auction_Service.entity;

import com.dinesh.Auction_Service.enums.SettlementStatus;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
public class AuctionSettlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private Integer auctionId;

    private Integer winnerId;

    private Integer sellerId;

    private BigDecimal winningAmount;

    private String settleReferenceId;

    private String creditReferenceId;

    @Enumerated(EnumType.STRING)
    private SettlementStatus status;
}
