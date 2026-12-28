package com.dinesh.Wallet_Service.serviceTest;
import com.dinesh.Wallet_Service.dto.FundsRequest;
import com.dinesh.Wallet_Service.entity.Wallet;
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

import static org.junit.jupiter.api.Assertions.*;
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
    private FundsRequest dto;

    @BeforeEach
    void setUp() {

        wallet = new Wallet();
        wallet.setId(1);
        wallet.setBalance(BigDecimal.valueOf(1000));
        wallet.setReservedAmount(BigDecimal.ZERO);
        wallet.setUserId(1);


        dto = new FundsRequest();
        dto.setAmount(BigDecimal.valueOf(100));
        dto.setReferenceId("REF-123");
        dto.setUserId(1);
    }

    @Test
    void reserveFunds_shouldReserveFundsSuccessfully() {

        when(walletRepository.findByUserId(1))
                .thenReturn(Optional.of(wallet));

        when(walletTransactionRepository
                .findByWalletIdAndReferenceId(1, "REF-123"))
                .thenReturn(Optional.empty());

        walletService.reserveFunds(dto);

        assertEquals(
                BigDecimal.valueOf(1000),
                wallet.getBalance()
        );

        assertEquals(
                BigDecimal.valueOf(100),
                wallet.getReservedAmount()
        );

        verify(walletRepository).save(wallet);

        verify(walletTransactionRepository).save(any());
    }

    @Test
    void creditFunds_shouldCreditFundsSuccessfully() {

        when(walletRepository.findByUserId(1))
                .thenReturn(Optional.of(wallet));

        when(walletTransactionRepository
                .findByWalletIdAndReferenceId(1, "REF-123"))
                .thenReturn(Optional.empty());

        walletService.creditFunds(dto);

        assertEquals(
                BigDecimal.valueOf(1100),
                wallet.getBalance()
        );

        verify(walletRepository).save(wallet);

        verify(walletTransactionRepository).save(any());
    }

    @Test
    void releaseFunds_shouldReleaseFundsSuccessfully() {

        // Simulate previously reserved funds
        wallet.setBalance(BigDecimal.valueOf(900));
        wallet.setReservedAmount(BigDecimal.valueOf(100));

        when(walletRepository.findByUserId(1))
                .thenReturn(Optional.of(wallet));

        when(walletTransactionRepository
                .findByWalletIdAndReferenceId(1, "REF-123"))
                .thenReturn(Optional.empty());

        walletService.releaseFunds(dto);


        assertEquals(
                BigDecimal.valueOf(900),
                wallet.getBalance()
        );

        // Reserved amount should decrease
        assertEquals(
                BigDecimal.ZERO,
                wallet.getReservedAmount()
        );

        verify(walletRepository).save(wallet);

        verify(walletTransactionRepository).save(any());
    }

    @Test
    void releaseFunds_shouldFailWhenReservedAmountIsInsufficient() {

        wallet.setBalance(BigDecimal.valueOf(900));
        wallet.setReservedAmount(BigDecimal.valueOf(50));

        when(walletRepository.findByUserId(1))
                .thenReturn(Optional.of(wallet));

        when(walletTransactionRepository
                .findByWalletIdAndReferenceId(1, "REF-123"))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> walletService.releaseFunds(dto)
        );

        assertEquals(
                BigDecimal.valueOf(900),
                wallet.getBalance()
        );

        assertEquals(
                BigDecimal.valueOf(50),
                wallet.getReservedAmount()
        );
    }
}
