package com.demo.upimesh.controller;

import com.demo.upimesh.model.MeshPacket;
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
        model.addAttribute("accounts",
                accountRepository.findAll());
        model.addAttribute("transactions",
                transactionRepository.findAll());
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
}