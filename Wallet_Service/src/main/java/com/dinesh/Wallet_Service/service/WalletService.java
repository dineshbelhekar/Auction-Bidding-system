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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class WalletService {

    private final WalletRepository walletRepository;

    private final WalletTransactionRepository walletTransactionRepository;

    public WalletService(WalletRepository walletRepository,
                         WalletTransactionRepository walletTransactionRepository){
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
    }

    private String generateReferenceID(){
        return UUID.randomUUID().toString();
    }

    private Boolean isValidTransaction(Integer walletID, String referenceId){
       Optional<WalletTransaction> existingTransaction
               = walletTransactionRepository
               .findByWalletIdAndReferenceId(walletID, referenceId);

       if(existingTransaction.isPresent()){
           WalletTransaction transaction = existingTransaction.get();
           return !transaction.getStatus().equals(TransactionStatus.SUCCESS);
       }
       return true;
    }

    private Wallet getWallet(Integer userId){
        return walletRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new WalletException("Wallet not found")
                );
    }

    private Integer getLoggedInUserId(){
        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        String id = (String) auth.getPrincipal();
        return Integer.parseInt(id);
    }


    @Transactional
    public void reserveFunds(FundsRequestDTO request) {
        Wallet wallet = getWallet(request.getUserId());

        if (!isValidTransaction(wallet.getId(), request.getReferenceId())){
            throw new WalletException("Transaction Already done");
        }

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

        Wallet wallet = getWallet(request.getUserId());

        if (!isValidTransaction(wallet.getId(), request.getReferenceId())){
            throw new WalletException("Transaction Already done");
        }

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

        Wallet wallet = getWallet(request.getUserId());

        if (!isValidTransaction(wallet.getId(), request.getReferenceId())){
            throw new WalletException("Transaction Already done");
        }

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

        Wallet wallet = getWallet(request.getUserId());

        if (!isValidTransaction(wallet.getId(), request.getReferenceId())){
            throw new WalletException("Transaction Already done");
        }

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

        Wallet wallet = getWallet(request.getUserId());

        if (!isValidTransaction(wallet.getId(), request.getReferenceId())){
            throw new WalletException("Transaction Already done");
        }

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

    @Transactional
    public void withdrawFunds( BigDecimal amount) {
        Wallet wallet = getWallet(getLoggedInUserId());

        BigDecimal availableBalance = wallet.getBalance().subtract(wallet.getReservedAmount());

        if(availableBalance.compareTo(amount) < 0){
            throw new InsufficientBalanceException("Insufficient Balance ");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));

        WalletTransaction walletTransaction = new WalletTransaction();

        walletTransaction.setWalletId(wallet.getId());
        walletTransaction.setType(TransactionType.WITHDRAWAL);
        walletTransaction.setStatus(TransactionStatus.SUCCESS);
        walletTransaction.setReferenceId(generateReferenceID());
        walletTransaction.setAmount(amount);
        walletTransaction.setDescription("Money Withdrawal");

        walletRepository.save(wallet);
        walletTransactionRepository.save(walletTransaction);
    }

    public List<WalletTransaction> getTransactionHistory() {
        Wallet wallet = getWallet(getLoggedInUserId());
        return walletTransactionRepository.findAllByWalletId(wallet.getId());
    }


    public Wallet getByWallet() {
        return getWallet(getLoggedInUserId());
    }
}
