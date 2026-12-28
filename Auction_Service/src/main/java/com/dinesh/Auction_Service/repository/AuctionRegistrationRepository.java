package com.dinesh.Auction_Service.repository;

import com.dinesh.Auction_Service.entity.AuctionRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuctionRegistrationRepository extends JpaRepository<AuctionRegistration, Integer> {


}
