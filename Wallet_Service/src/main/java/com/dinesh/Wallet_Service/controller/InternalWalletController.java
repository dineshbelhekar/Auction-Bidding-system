package com.dinesh.Wallet_Service.controller;

import com.dinesh.Wallet_Service.dto.FundsRequest;
import com.dinesh.Wallet_Service.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/wallet")
public class InternalWalletController {

    private final WalletService walletService;

    public InternalWalletController(WalletService walletService){
        this.walletService = walletService;
    }

    @PostMapping("/reserve")
    public ResponseEntity<Void> reserve(@RequestBody FundsRequest fundsRequest){
        walletService.reserveFunds(fundsRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/credit")
    public ResponseEntity<Void> credit(@RequestBody FundsRequest fundsRequest){
        walletService.creditFunds(fundsRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/release")
    public ResponseEntity<Void> release(@RequestBody FundsRequest fundsRequest){
        walletService.releaseFunds(fundsRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/settle")
    public ResponseEntity<Void> settle(@RequestBody FundsRequest fundsRequest){
        walletService.settleFunds(fundsRequest);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/refund")
    public ResponseEntity<Void> refund(@RequestBody FundsRequest fundsRequest){
        walletService.refund(fundsRequest);
        return ResponseEntity.ok().build();
    }

}
