package com.demo.upimesh;

import com.demo.upimesh.model.Account;
import com.demo.upimesh.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Author : Devanshu Jain (DJ)
 * Automatically loads 4 demo accounts
 * when the application starts
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AccountRepository accountRepository;

    @Override
    public void run(String... args) {
        createAccount("devanshu@upi", "Devanshu Jain", 10000.0);
        createAccount("priya@upi",    "Priya Singh",    3000.0);
        createAccount("amit@upi",     "Amit Kumar",     8000.0);
        createAccount("neha@upi",     "Neha Gupta",     2000.0);
    }

    private void createAccount(String upiId,
                               String name,
                               double balance) {
        Account acc = new Account();
        acc.setUpiId(upiId);
        acc.setHolderName(name);
        acc.setBalance(balance);
        accountRepository.save(acc);
    }
}