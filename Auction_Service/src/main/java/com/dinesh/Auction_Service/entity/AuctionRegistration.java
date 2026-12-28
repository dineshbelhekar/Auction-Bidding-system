package com.dinesh.Auction_Service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"user_id", "auction_id"}
                )
        },
        indexes = {
                @Index(name = "idx_registration_user", columnList = "user_id"),
                @Index(name = "idx_registration_auction", columnList = "auction_id")
        }
)
public class AuctionRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auction_id", nullable = false)
    private Auctions auctions;

    private LocalDateTime registeredAt;
}
