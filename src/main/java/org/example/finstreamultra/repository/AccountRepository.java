package org.example.finstreamultra.repository;

import jakarta.persistence.LockModeType;
import org.example.finstreamultra.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accountNumber =: accountNumber")
    Optional<Account> findAccountNumberWithLock(String accountNumber);
    Optional<Account> findAccountNumber(String accountNumber);

}
