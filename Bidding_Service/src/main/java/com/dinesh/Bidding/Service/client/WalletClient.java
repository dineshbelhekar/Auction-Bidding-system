package com.dinesh.Bidding.Service.client;

import com.dinesh.Bidding.Service.dto.FundsRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "wallet-service")
public interface WalletClient {

    @PostMapping("/wallet/reserve")
    public ResponseEntity<Void> reserve(@RequestBody FundsRequest request);

}
