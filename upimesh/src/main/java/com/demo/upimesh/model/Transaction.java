package com.demo.upimesh.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Author : Devanshu Jain (DJ)
 * Records every payment — settled or rejected
 * packetHash is unique to prevent duplicate entries
 */
@Data
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String senderUpiId;
    private String receiverUpiId;
    private Double amount;

    @Column(unique = true)
    private String packetHash;   // SHA-256 hash for deduplication

    private String status;       // SETTLED or REJECTED
    private LocalDateTime settledAt;
}