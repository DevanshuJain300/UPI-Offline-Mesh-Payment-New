package com.demo.upimesh.service;

import com.demo.upimesh.model.Account;
import com.demo.upimesh.model.MeshPacket;
import com.demo.upimesh.model.Transaction;
import com.demo.upimesh.repository.AccountRepository;
import com.demo.upimesh.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Author : Devanshu Jain (DJ)
 *
 * Simulates a bridge node that has regained internet
 * and uploads queued mesh packets to the backend.
 *
 * Steps:
 * 1. Check if packet is expired (TTL)
 * 2. Check for duplicate packets (idempotency)
 * 3. Decrypt the payment data
 * 4. Validate sender balance
 * 5. Settle or reject the payment
 * 6. Record in transaction ledger
 */
@Service
@RequiredArgsConstructor
public class BridgeIngestionService {

    private final AccountRepository     accountRepository;
    private final TransactionRepository transactionRepository;
    private final EncryptionService     encryptionService;

    @Value("${mesh.packet.ttl}")
    private long packetTtlSeconds;

    @Transactional
    public String ingestPacket(MeshPacket packet) {
        try {

            // STEP 1 — TTL check
            long ageSeconds =
                    (System.currentTimeMillis() - packet.getTimestamp()) / 1000;
            if (ageSeconds > packetTtlSeconds) {
                return "REJECTED: Packet expired (too old)";
            }

            // STEP 2 — Idempotency check
            Optional<Transaction> existing =
                    transactionRepository
                            .findByPacketHash(packet.getPacketHash());
            if (existing.isPresent()) {
                return "REJECTED: Duplicate packet already settled";
            }

            // STEP 3 — Decrypt AES key → decrypt payload
            SecretKey aesKey =
                    encryptionService.decryptAesKey(
                            packet.getEncryptedAesKey());

            String payload =
                    encryptionService.decryptPayload(
                            packet.getEncryptedPayload(), aesKey);

            // payload format → "sender|receiver|amount"
            String[] parts       = payload.split("\\|");
            String senderUpiId   = parts[0];
            String receiverUpiId = parts[1];
            double amount        = Double.parseDouble(parts[2]);

            // STEP 4 — Fetch accounts
            Account sender = accountRepository
                    .findByUpiId(senderUpiId)
                    .orElseThrow(() ->
                            new RuntimeException("Sender not found: "
                                    + senderUpiId));

            Account receiver = accountRepository
                    .findByUpiId(receiverUpiId)
                    .orElseThrow(() ->
                            new RuntimeException("Receiver not found: "
                                    + receiverUpiId));

            // STEP 5 — Balance check
            if (sender.getBalance() < amount) {
                saveTransaction(senderUpiId, receiverUpiId,
                        amount, packet.getPacketHash(), "REJECTED");
                return "REJECTED: Insufficient balance";
            }

            // STEP 6 — Settle payment
            sender.setBalance(sender.getBalance() - amount);
            receiver.setBalance(receiver.getBalance() + amount);
            accountRepository.save(sender);
            accountRepository.save(receiver);

            // STEP 7 — Record in ledger
            saveTransaction(senderUpiId, receiverUpiId,
                    amount, packet.getPacketHash(), "SETTLED");

            return "SETTLED: ₹" + amount
                    + " from " + senderUpiId
                    + " to "   + receiverUpiId;

        } catch (Exception e) {
            return "REJECTED: Error — " + e.getMessage();
        }
    }

    private void saveTransaction(
            String sender, String receiver,
            double amount, String hash, String status) {

        Transaction tx = new Transaction();
        tx.setSenderUpiId(sender);
        tx.setReceiverUpiId(receiver);
        tx.setAmount(amount);
        tx.setPacketHash(hash);
        tx.setStatus(status);
        tx.setSettledAt(LocalDateTime.now());
        transactionRepository.save(tx);
    }
}