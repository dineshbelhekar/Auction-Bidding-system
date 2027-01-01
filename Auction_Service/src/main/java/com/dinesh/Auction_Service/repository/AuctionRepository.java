package com.dinesh.Auction_Service.repository;

import com.dinesh.Auction_Service.entity.Auctions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuctionRepository extends JpaRepository<Auctions, Integer> {

    List<Auctions> findAllBysellerID(Integer id);

    List<Auctions> findByEndTimeBeforeAndWinnerDeclaredFalse(LocalDateTime currentTime);

    @Modifying
    @Query("UPDATE Auctions a SET a.winnerDeclared = true WHERE a.id = :auctionId")
    void updateWinnerDeclared(@Param("auctionId") Integer auctionId);

}
