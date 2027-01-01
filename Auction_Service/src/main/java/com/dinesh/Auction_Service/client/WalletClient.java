package com.dinesh.Auction_Service.client;

import com.dinesh.Auction_Service.dto.FundsRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "wallet-service")
public interface WalletClient {

    @PostMapping("/wallet/credit")
    ResponseEntity<Void> credit(@RequestBody FundsRequest fundsRequest);


    @PostMapping("/settle")
    ResponseEntity<Void> settle(@RequestBody FundsRequest fundsRequest);
}
