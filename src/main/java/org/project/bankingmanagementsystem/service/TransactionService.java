package org.project.bankingmanagementsystem.service;

import org.project.bankingmanagementsystem.entity.Transaction;
import org.project.bankingmanagementsystem.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    //Helper method to record a new transaction log entry
    public void recordTransaction(String type, BigDecimal amount, String sourceAccountNumber, String destinationAccountNumber){
        Transaction transaction = new Transaction(type, amount, sourceAccountNumber, destinationAccountNumber, LocalDateTime.now());
        transactionRepository.save(transaction);
    }

    //Pulls all transactions where the account was either the sender or the receiver
    public List<Transaction> getHistoryByAccountNumber(String accountNumber){
        return transactionRepository
                .findBySourceAccountNumberOrDestinationAccountNumberOrderByTimeStampDesc(accountNumber, accountNumber);

    }
}
