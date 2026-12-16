
package com.devnest.wallet.repository;

import com.devnest.wallet.entity.Wallet;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.List;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    List<Wallet> findByOwner_Email(String email);

    Optional<Wallet> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.accountNumber = :accountNumber")
    Optional<Wallet> findByAccountNumberForUpdate(
            @Param("accountNumber") String accountNumber
    );
    Optional<Wallet> findByAccountNumberAndOwner_Email(
        String accountNumber,
        String email
    );
    boolean existsByAccountNumberAndOwner_Email(
    String accountNumber,
    String email
    );
}
