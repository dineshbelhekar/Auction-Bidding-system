package com.dinesh.Wallet_Service.controller;

import com.dinesh.Wallet_Service.entity.Wallet;
import com.dinesh.Wallet_Service.entity.WalletTransaction;
import com.dinesh.Wallet_Service.service.WalletService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/wallet")
public class WalletController{

    private final WalletService walletService;

    public WalletController(WalletService walletService){
        this.walletService = walletService;
    }

    @GetMapping("/get")
    public ResponseEntity<Wallet> getWallet(){
        Wallet wallet = walletService.getByWallet();
        return new ResponseEntity<>(wallet, HttpStatus.OK);
    }

    @PutMapping("/withdraw")
    public ResponseEntity<Void> withdraw(@PathVariable BigDecimal amount){
        walletService.withdrawFunds(amount);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/transactions")
    public List<WalletTransaction> getTransactions(){
        return walletService.getTransactionHistory();
    }
}
