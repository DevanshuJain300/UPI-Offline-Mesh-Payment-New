package com.demo.upimesh.controller;

import com.demo.upimesh.model.MeshPacket;
import com.demo.upimesh.model.Account;
import com.demo.upimesh.model.Transaction;
import java.util.List;
import com.demo.upimesh.repository.AccountRepository;
import com.demo.upimesh.repository.TransactionRepository;
import com.demo.upimesh.service.BridgeIngestionService;
import com.demo.upimesh.service.EncryptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import javax.crypto.SecretKey;

/**
 * Author : Devanshu Jain (DJ)
 * Handles all HTTP requests
 * GET  / → show dashboard
 * POST /send → encrypt + send mesh packet
 */
@Controller
@RequiredArgsConstructor
public class MeshController {

    private final BridgeIngestionService  bridgeIngestionService;
    private final AccountRepository       accountRepository;
    private final TransactionRepository   transactionRepository;
    private final EncryptionService       encryptionService;

    // Show dashboard with accounts and transactions
    @GetMapping("/")
    public String dashboard(Model model) {
        List<Account> accounts = accountRepository.findAll();
        List<Transaction> transactions = transactionRepository.findAll();

        // Calculate stats
        long totalSettled = transactions.stream()
                .filter(t -> t.getStatus().equals("SETTLED"))
                .count();

        long totalRejected = transactions.stream()
                .filter(t -> t.getStatus().equals("REJECTED"))
                .count();

        double totalAmount = transactions.stream()
                .filter(t -> t.getStatus().equals("SETTLED"))
                .mapToDouble(Transaction::getAmount)
                .sum();

        model.addAttribute("accounts",      accounts);
        model.addAttribute("transactions",  transactions);
        model.addAttribute("totalSettled",  totalSettled);
        model.addAttribute("totalRejected", totalRejected);
        model.addAttribute("totalAmount",   totalAmount);

        return "dashboard";
    }

    // Handle payment form submission
    @PostMapping("/send")
    public String sendPayment(
            @RequestParam String senderUpiId,
            @RequestParam String receiverUpiId,
            @RequestParam Double amount,
            Model model) {
        try {
            // Build encrypted mesh packet
            SecretKey aesKey =
                    encryptionService.generateAesKey();

            String payload =
                    senderUpiId + "|" + receiverUpiId + "|" + amount;

            String encryptedPayload =
                    encryptionService.encryptPayload(payload, aesKey);

            String encryptedAesKey =
                    encryptionService.encryptAesKey(aesKey);

            String hash =
                    encryptionService.generateHash(
                            payload + System.currentTimeMillis());

            MeshPacket packet = new MeshPacket();
            packet.setSenderUpiId(senderUpiId);
            packet.setReceiverUpiId(receiverUpiId);
            packet.setAmount(amount);
            packet.setEncryptedPayload(encryptedPayload);
            packet.setEncryptedAesKey(encryptedAesKey);
            packet.setPacketHash(hash);
            packet.setTimestamp(System.currentTimeMillis());

            // Send to bridge for settlement
            String result =
                    bridgeIngestionService.ingestPacket(packet);
            model.addAttribute("result", result);

        } catch (Exception e) {
            model.addAttribute("result", "ERROR: " + e.getMessage());
        }

        return "redirect:/";
    }
    // Register new account
    @PostMapping("/register")
    public String registerAccount(
            @RequestParam String upiId,
            @RequestParam String holderName,
            @RequestParam Double initialBalance) {

        // Check if UPI ID already taken
        if (accountRepository.findByUpiId(upiId).isPresent()) {
            return "redirect:/";
        }

        // Create and save new account
        Account acc = new Account();
        acc.setUpiId(upiId);
        acc.setHolderName(holderName);
        acc.setBalance(initialBalance);
        accountRepository.save(acc);

        return "redirect:/";
    }
}