package com.demo.upimesh.model;

import lombok.Data;

/**
 * Author : Devanshu Jain (DJ)
 * Encrypted wire format for payments
 * travelling through the mesh network
 * phone to phone without internet
 */
@Data
public class MeshPacket {
    private String senderUpiId;
    private String receiverUpiId;
    private Double amount;
    private String encryptedPayload;   // AES-256-GCM encrypted
    private String encryptedAesKey;    // RSA-OAEP encrypted AES key
    private String packetHash;         // SHA-256 hash
    private long timestamp;            // for TTL check
}