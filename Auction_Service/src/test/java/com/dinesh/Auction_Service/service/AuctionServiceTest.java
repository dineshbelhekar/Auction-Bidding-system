package com.dinesh.Auction_Service.service;


import com.dinesh.Auction_Service.entity.AuctionRegistration;
import com.dinesh.Auction_Service.entity.Auctions;
import com.dinesh.Auction_Service.entity.Product;
import com.dinesh.Auction_Service.exception.AuctionException;
import com.dinesh.Auction_Service.repository.AuctionRegistrationRepository;
import com.dinesh.Auction_Service.repository.AuctionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuctionServiceTest {

    @Mock
    private AuctionRepository auctionRepository;

    @Mock
    private AuctionRegistrationRepository registrationRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private AuctionService auctionService;

    private Product product;
    private Auctions auction;
    private AuctionRegistration auctionRegistration;

    @BeforeEach
    void setUp() {

        product = new Product();
        product.setId(1);
        product.setSellerId(10);
        product.setDescription("iPhone 15");

        auction = new Auctions();
        auction.setId(1);
        auction.setBasePrice(BigDecimal.valueOf(50000.0));
        auction.setCurrentPrice(BigDecimal.valueOf(50000.0));
        auction.setStatus(true);
        auction.setEndTime(LocalDateTime.now().plusMinutes(10));

        auctionRegistration = new AuctionRegistration();
    }

    private void setAuthenticatedUser(int userId) {


        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        String.valueOf(userId),
                        null,
                        Collections.emptyList()
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    @Test
    void saveNewAuction_shouldCreateAuctionSuccessfully() {

        // Arrange
        when(productService.getById(1)).thenReturn(product);

        // Act
        auctionService.saveNewAuction(1, auction);

        // Assert
        assertEquals(product, auction.getProduct());
        assertEquals(product.getSellerId(), auction.getSellerID());

        verify(productService, times(1)).getById(1);
        verify(auctionRepository, times(1)).save(auction);

    }

    @Test
    void registerAuction_shouldRegisterAuctionSuccessfully() {

        // Arrange
        when(auctionRepository.findById(1))
                .thenReturn(Optional.of(auction));

        // Act
        setAuthenticatedUser(1);
        auctionService.registerAuction(1);

        // Assert
        verify(auctionRepository, times(1)).findById(1);

        verify(registrationRepository, times(1))
                .save(any(AuctionRegistration.class));

        ArgumentCaptor<AuctionRegistration> captor =
                ArgumentCaptor.forClass(AuctionRegistration.class);

        verify(registrationRepository).save(captor.capture());

        assertEquals(1, captor.getValue().getUserId());
    }

    @Test
    void registerAuction_shouldThrowExceptionWhenAuctionNotFound() {

        // Arrange
        when(auctionRepository.findById(1))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AuctionException.class,
                () -> auctionService.registerAuction(1));

        verify(registrationRepository, never())
                .save(any(AuctionRegistration.class));
    }

    @Test
    void registerAuction_shouldThrowExceptionAtExactEndTime() {

        // Arrange
        auction.setEndTime(LocalDateTime.now());

        when(auctionRepository.findById(1))
                .thenReturn(Optional.of(auction));

        // Act & Assert
        assertThrows(AuctionException.class,
                () -> auctionService.registerAuction(1));

        verify(registrationRepository, never())
                .save(any(AuctionRegistration.class));
    }


}
