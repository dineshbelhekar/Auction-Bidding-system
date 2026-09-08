package com.dinesh.Wallet_Service.service;

import com.dinesh.Wallet_Service.dto.FundsRequestDTO;
import com.dinesh.Wallet_Service.entity.Wallet;
import com.dinesh.Wallet_Service.entity.WalletTransaction;
import com.dinesh.Wallet_Service.enums.TransactionStatus;
import com.dinesh.Wallet_Service.enums.TransactionType;
import com.dinesh.Wallet_Service.exception.InsufficientBalanceException;
import com.dinesh.Wallet_Service.exception.WalletException;
import com.dinesh.Wallet_Service.repository.WalletRepository;
import com.dinesh.Wallet_Service.repository.WalletTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {

    private final WalletRepository walletRepository;

    private final WalletTransactionRepository walletTransactionRepository;

    public WalletService(WalletRepository walletRepository,
                         WalletTransactionRepository walletTransactionRepository){
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
    }

    @Transactional
    public void reserveFunds(FundsRequestDTO request) {

        Wallet wallet = walletRepository
                .findByUserId(request.getUserId())
                .orElseThrow(() ->
                        new WalletException("Wallet not found")
                );

        WalletTransaction transaction = new WalletTransaction();

        transaction.setWalletId(wallet.getId());
        transaction.setType(TransactionType.RESERVE);
        transaction.setReferenceId(request.getReferenceId());
        transaction.setAmount(request.getAmount());

        BigDecimal availableBalance =
                wallet.getBalance()
                        .subtract(wallet.getReservedAmount());

        if (availableBalance.compareTo(request.getAmount()) < 0) {

            transaction.setStatus(TransactionStatus.FAILED);
            walletTransactionRepository.save(transaction);

            throw new InsufficientBalanceException(
                    "Insufficient available balance"
            );
        }

        wallet.setReservedAmount(
                wallet.getReservedAmount()
                        .add(request.getAmount())
        );
        walletRepository.save(wallet);

        transaction.setStatus(TransactionStatus.SUCCESS);
        walletTransactionRepository.save(transaction);
    }

    @Transactional
    public void creditFunds(FundsRequestDTO request) {

        Wallet wallet = walletRepository
                .findByUserId(request.getUserId())
                .orElseThrow(() ->
                        new WalletException("Wallet not found")
                );

        WalletTransaction transaction = new WalletTransaction();

        transaction.setWalletId(wallet.getId());
        transaction.setType(TransactionType.DEPOSIT);
        transaction.setReferenceId(request.getReferenceId());
        transaction.setAmount(request.getAmount());

        wallet.setBalance(
                wallet.getBalance()
                        .add(request.getAmount())
        );
        walletRepository.save(wallet);

        transaction.setStatus(TransactionStatus.SUCCESS);
        walletTransactionRepository.save(transaction);

    }

    @Transactional
    public void releaseFunds(FundsRequestDTO request) {

        Wallet wallet = walletRepository
                .findByUserId(request.getUserId())
                .orElseThrow(() ->
                        new WalletException("Wallet not found")
                );

        WalletTransaction transaction = new WalletTransaction();

        transaction.setWalletId(wallet.getId());
        transaction.setType(TransactionType.RELEASE);
        transaction.setReferenceId(request.getReferenceId());
        transaction.setAmount(request.getAmount());

        if (wallet.getReservedAmount().compareTo(request.getAmount()) < 0){
            transaction.setStatus(TransactionStatus.FAILED);
            walletTransactionRepository.save(transaction);
            throw new WalletException(" Funds not released ");
        }
        wallet.setReservedAmount(
                wallet.getReservedAmount()
                        .subtract(request.getAmount())
        );
        walletRepository.save(wallet);

        transaction.setStatus(TransactionStatus.SUCCESS);
        walletTransactionRepository.save(transaction);
    }


    @Transactional
    public void settleFunds(FundsRequestDTO request) {
        Wallet wallet = walletRepository
                .findByUserId(request.getUserId())
                .orElseThrow(() ->
                        new WalletException("Wallet not found")
                );

        WalletTransaction transaction = new WalletTransaction();

        transaction.setWalletId(wallet.getId());
        transaction.setType(TransactionType.SETTLEMENT);
        transaction.setReferenceId(request.getReferenceId());
        transaction.setAmount(request.getAmount());

        if (wallet.getReservedAmount().compareTo(request.getAmount()) < 0){
            transaction.setStatus(TransactionStatus.FAILED);
            walletTransactionRepository.save(transaction);
            throw new WalletException(" Funds not settled ");
        }

        wallet.setReservedAmount(
                wallet.getReservedAmount()
                        .subtract(request.getAmount())
        );

        wallet.setBalance(
                wallet.getBalance()
                        .subtract(request.getAmount())
        );
        walletRepository.save(wallet);

        transaction.setStatus(TransactionStatus.SUCCESS);
        walletTransactionRepository.save(transaction);
    }

    @Transactional
    public void refund(FundsRequestDTO request) {

        Wallet wallet = walletRepository
                .findByUserId(request.getUserId())
                .orElseThrow(() ->
                        new WalletException("Wallet not found")
                );

        WalletTransaction transaction = new WalletTransaction();

        transaction.setWalletId(wallet.getId());
        transaction.setType(TransactionType.REFUND);
        transaction.setReferenceId(request.getReferenceId());
        transaction.setAmount(request.getAmount());

        wallet.setBalance(
                wallet.getBalance()
                        .add(request.getAmount())
        );
        walletRepository.save(wallet);

        transaction.setStatus(TransactionStatus.SUCCESS);
        walletTransactionRepository.save(transaction);
    }
}
