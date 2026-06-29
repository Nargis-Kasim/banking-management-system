package org.project.bankingmanagementsystem.repository;

import org.project.bankingmanagementsystem.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findBySourceAccountNumberOrDestinationAccountNumberOrderByTimeStampDesc(String sourceAccountNumber, String destinationAccountNumber);
}
