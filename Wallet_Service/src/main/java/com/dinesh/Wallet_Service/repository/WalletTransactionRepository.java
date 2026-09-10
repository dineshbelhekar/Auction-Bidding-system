package com.dinesh.Wallet_Service.repository;

import com.dinesh.Wallet_Service.entity.WalletTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, Integer> {

    Optional<WalletTransaction> findByWalletIdAndReferenceId(
            Integer walletId,
            String referenceId
    );

    List<WalletTransaction> findAllByWalletId(Integer id);
}
