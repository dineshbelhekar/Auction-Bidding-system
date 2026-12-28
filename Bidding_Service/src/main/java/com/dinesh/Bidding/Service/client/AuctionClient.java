package com.dinesh.Bidding.Service.client;

import com.dinesh.Bidding.Service.dto.AuctionValidationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "auction-service")   // must match spring.application.name of auction-service in Eureka
public interface AuctionClient {

    @GetMapping("/auction/isvalid/{auctionId}")
    ResponseEntity<AuctionValidationResponse> isValid(@PathVariable("auctionId") Integer auctionId);
}
