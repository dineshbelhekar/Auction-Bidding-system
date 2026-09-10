package com.dinesh.Wallet_Service.serviceTest;

import com.dinesh.Wallet_Service.dto.FundsRequestDTO;
import com.dinesh.Wallet_Service.entity.Wallet;
import com.dinesh.Wallet_Service.entity.WalletTransaction;
import com.dinesh.Wallet_Service.enums.TransactionStatus;
import com.dinesh.Wallet_Service.repository.WalletRepository;
import com.dinesh.Wallet_Service.repository.WalletTransactionRepository;
import com.dinesh.Wallet_Service.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private WalletTransactionRepository walletTransactionRepository;

    @InjectMocks
    private WalletService walletService;

    private Wallet wallet;
    private FundsRequestDTO dto;
    private WalletTransaction walletTransaction;

    @BeforeEach
    void setUp() {

        wallet = new Wallet();
        wallet.setId(1);
        wallet.setBalance(BigDecimal.valueOf(1000));
        wallet.setReservedAmount(BigDecimal.ZERO);
        wallet.setUserId(1);

        dto = new FundsRequestDTO();
        dto.setAmount(BigDecimal.valueOf(100));
        dto.setReferenceId("REF-123");
        dto.setUserId(1);

        walletTransaction = new WalletTransaction();
        walletTransaction.setWalletId(1);
        walletTransaction.setReferenceId("REF-123");
        walletTransaction.setStatus(TransactionStatus.FAILED);
    }

    @Test
    void reserveFunds_shouldReserveFundsSuccessfully() {

        when(walletRepository.findByUserId(1))
                .thenReturn(Optional.of(wallet));



//        when(walletTransactionRepository
//                .findByWalletIdAndReferenceId(1, "REF-123"))
//                .thenReturn(Optional.empty());


        when(walletTransactionRepository
                .findByWalletIdAndReferenceId(1, "REF-123"))
                .thenReturn(Optional.of(walletTransaction));

        walletService.reserveFunds(dto);

        assertEquals(
                BigDecimal.valueOf(100),
                wallet.getReservedAmount()
        );

        verify(walletRepository).save(wallet);

        verify(walletTransactionRepository)
                .save(any());
    }

    @Test
    void creditFunds_shouldCreditFundsSuccessfully(){
        when(walletRepository.findByUserId(1))
                .thenReturn(Optional.of(wallet));

        when(walletTransactionRepository
                .findByWalletIdAndReferenceId(1,"REF-123"))
                .thenReturn(Optional.of(walletTransaction));


        walletService.creditFunds(dto);

        assertEquals(
                BigDecimal.valueOf(1100),
                wallet.getBalance()
        );

        verify(walletRepository).save(wallet);
        verify(walletTransactionRepository).save(any());
    }

}