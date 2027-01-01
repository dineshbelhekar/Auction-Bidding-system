package com.dinesh.Bidding.Service.entity;

import com.dinesh.Bidding.Service.enums.BidStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        indexes = {
                @Index(name = "idx_bid_auction", columnList = "auction_id"),
                @Index(name = "idx_bid_user", columnList = "user_id"),
                @Index(name = "idx_bid_amount", columnList = "amount")
        }
)
public class Bid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private Integer auctionId;

    @Column(nullable = false)
    private Integer userId;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private BidStatus status;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;


}
