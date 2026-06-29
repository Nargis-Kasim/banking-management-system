package org.project.bankingmanagementsystem.controller;

import org.project.bankingmanagementsystem.entity.Account;
import org.project.bankingmanagementsystem.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.node.BigIntegerNode;

import java.math.BigDecimal;
import java.security.Principal;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }
    // GET http://localhost:8080/api/account/balance
    @GetMapping("/balance")
    public ResponseEntity<BigDecimal> getBalance(Principal principal) {
        // principal.getName() extracts the subject from our JWT token automatically
        Account account = accountService.getAccountByUserName(principal.getName());
        return ResponseEntity.ok(account.getBalance());
    }
    // POST  http://localhost:8080/api/account/deposit?amount = 500
    @PostMapping("/deposit")
    public ResponseEntity<Account> deposit(Principal principal, @RequestParam BigDecimal amount) {
        Account updateAccount = accountService.deposit(principal.getName(),amount);
        return ResponseEntity.ok(updateAccount);
    }

    // POST http://localhost:8080/api/account/withdraw
    @PostMapping("/withdraw")
    public ResponseEntity<Account> withdraw(@RequestParam BigDecimal amount, Principal principal){

        // 1. Extract the verified username from the JWT principal context
        String userName = principal.getName();

        //2. Hand the extraction over to the business service layer
        Account updatedAccount = accountService.withdraw(userName, amount);

        // 3. Return the updated account model state with the new balance
        return  ResponseEntity.ok(updatedAccount);
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transferFunds(@RequestParam String destinationAccountNumber,
                                                @RequestParam BigDecimal amount,
                                                Principal principal){

        // 1. Get the logged in user's username
        String senderUserName = principal.getName();

       //Process the transaction block through the service layer

        accountService.transferFunds(senderUserName, destinationAccountNumber, amount);

        return ResponseEntity.ok("Transfer successful! Funds transferred cleanly.");
    }
}
