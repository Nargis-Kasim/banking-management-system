package org.project.bankingmanagementsystem.controller;

import org.project.bankingmanagementsystem.dto.TransactionDTO;
import org.project.bankingmanagementsystem.entity.Account;
import org.project.bankingmanagementsystem.entity.Transaction;
import org.project.bankingmanagementsystem.service.AccountService;
import org.project.bankingmanagementsystem.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final AccountService accountService;
    private final TransactionService transactionService;

    public TransactionController(AccountService accountService, TransactionService transactionService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    // GET http://localhost:8080/api/transactions/history
    @GetMapping("/history")
    public ResponseEntity<List<TransactionDTO>> getTransactionHistory(Principal principal){

        // 1. Identify who is logged in and extract their unique account number
        Account account = accountService.getAccountByUserName(principal.getName());

        // 2. Query the transaction service layer for their statement logs
        List<Transaction> history = transactionService.getHistoryByAccountNumber(account.getAccountNumber());

        // 3. Map Entity List -> DTO List using Java Streams
        List<TransactionDTO> dtoList = history.stream().map(tx-> new TransactionDTO(
                tx.getId(),
                tx.getTransactionType(),
                tx.getAmount(),
                tx.getSourceAccountNumber(),
                tx.getDestinationAccountNumber(),
                tx.getTimeStamp()
        )).collect(Collectors.toList());

        // 4. Return the converted DTO list to the API caller
        return ResponseEntity.ok(dtoList);
    }

}
