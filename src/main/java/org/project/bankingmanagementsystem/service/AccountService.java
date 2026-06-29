package org.project.bankingmanagementsystem.service;

import jakarta.transaction.Transactional;
import org.project.bankingmanagementsystem.entity.Account;
import org.project.bankingmanagementsystem.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionService transactionService;

    public AccountService(AccountRepository accountRepository, TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
    }

    public Account getAccountByUserName(String userName) {
        return accountRepository.findByUser_UserName(userName)
                .orElseThrow(() -> new RuntimeException("Account not found for user: " + userName));
    }

    // Updated Deposit Endpoint to save history Logs
    // 1. Deposit ledger with auditing
    @Transactional
    public Account deposit(String userName, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than Zero");
        }

        Account account = getAccountByUserName(userName);
        account.setBalance(account.getBalance().add(amount));
        Account savedAccount = accountRepository.save(account);

        // Automatically write a permanent history record
        transactionService.recordTransaction("DEPOSIT", amount, null, account.getAccountNumber());
        return savedAccount;
    }

    // 2. Withdraw with ledger auditing
    @Transactional
    public Account withdraw(String userName, BigDecimal amount) {
        Account account = accountRepository.findByUser_UserName(userName)
                .orElseThrow(()->new RuntimeException("Account profile is not found for the user: " + userName));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient fund!");
        }

        account.setBalance(account.getBalance().subtract(amount));
        Account savedAccount = accountRepository.save(account);

        // Record to transaction history (Source is the account, destination is null)
        transactionService.recordTransaction(
                "WITHDRAWAL",
                amount,
                account.getAccountNumber(),
                null);

        return savedAccount;
    }

    // 3. Fund transfer Flow with Ledger Auditing
    @Transactional
    public void transferFunds(String senderUserName, String destinationAccountNumber, BigDecimal amount){

        // 1. Fetch the sender's account from database
        Account senderAccount = accountRepository.findByUser_UserName(senderUserName)
                .orElseThrow(()-> new RuntimeException("Sender account profile is not found"));

        // 2. Safeguard: Prevent uesrs from sending money to themselves
        if (senderAccount.getBalance().equals(destinationAccountNumber)){
            throw  new RuntimeException("Action denied! You cannot transfer money to your own account.");
        }

        // 3. Overdraft Guard: Verify the sender has enough money
       if (senderAccount.getBalance().compareTo(amount)<0){
           throw new RuntimeException("Insufficient fund for this transfer request.");
       }

       // 4. Fetch the destination account from the database
        Account receiverAccount = accountRepository.findByAccountNumber(destinationAccountNumber)
                .orElseThrow(()-> new RuntimeException("Destination account number not found."));

       // 5. Deduct from sender and add to receiver
        senderAccount.setBalance(senderAccount.getBalance().subtract(amount));
        receiverAccount.setBalance(receiverAccount.getBalance().add(amount));

        // 6. Save both updated states to MYSQL
        accountRepository.save(senderAccount);
        accountRepository.save(receiverAccount);

        // 7. Log a complete dual audit trail entry to the transactions table

        transactionService.recordTransaction(
                "TRANSFER",
                amount,
                senderAccount.getAccountNumber(),
                receiverAccount.getAccountNumber()
        );
    }


}
