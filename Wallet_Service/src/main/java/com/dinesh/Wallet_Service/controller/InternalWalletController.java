package com.dinesh.Wallet_Service.controller;

import com.dinesh.Wallet_Service.dto.FundsRequestDTO;
import com.dinesh.Wallet_Service.service.WalletService;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity<HttpStatus> reserve(@RequestBody FundsRequestDTO fundsRequest){
        walletService.reserveFunds(fundsRequest);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/credit")
    public ResponseEntity<HttpStatus> credit(@RequestBody FundsRequestDTO fundsRequest){
        walletService.creditFunds(fundsRequest);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/release")
    public ResponseEntity<HttpStatus> release(@RequestBody FundsRequestDTO fundsRequest){
        walletService.releaseFunds(fundsRequest);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/settle")
    public ResponseEntity<HttpStatus> settle(@RequestBody FundsRequestDTO fundsRequest){
        walletService.settleFunds(fundsRequest);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/refund")
    public ResponseEntity<HttpStatus> refund(@RequestBody FundsRequestDTO fundsRequest){
        walletService.refund(fundsRequest);
        return new ResponseEntity<>(HttpStatus.OK);
    }

}
