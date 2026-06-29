package org.project.bankingmanagementsystem.repository;

import org.project.bankingmanagementsystem.entity.Account;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUser_UserName(String userName);
    // 2. Useful later when we want to transfer money between two different accounts
    Optional<Account> findByAccountNumber(String accountNumber);
}
