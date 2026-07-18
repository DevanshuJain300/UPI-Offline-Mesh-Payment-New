package com.demo.upimesh.service;

import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.*;
import java.util.Base64;

/**
 * Author : Devanshu Jain (DJ)
 * Handles all encryption and decryption logic
 *
 * Flow:
 * 1. Generate AES-256 key
 * 2. Encrypt payment data with AES-256-GCM
 * 3. Encrypt AES key with RSA-OAEP 2048
 * 4. Generate SHA-256 hash for deduplication
 */
@Service
public class EncryptionService {

    private static final int GCM_TAG_LENGTH = 128;
    private static final int GCM_IV_LENGTH  = 12;

    private final KeyPair rsaKeyPair;

    public EncryptionService() throws NoSuchAlgorithmException {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        this.rsaKeyPair = gen.generateKeyPair();
    }

    // Encrypt payment payload using AES-256-GCM
    public String encryptPayload(String plainText,
                                 SecretKey aesKey) throws Exception {
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, aesKey,
                new GCMParameterSpec(GCM_TAG_LENGTH, iv));

        byte[] encrypted = cipher.doFinal(plainText.getBytes());

        ByteBuffer buffer =
                ByteBuffer.allocate(iv.length + encrypted.length);
        buffer.put(iv);
        buffer.put(encrypted);

        return Base64.getEncoder().encodeToString(buffer.array());
    }

    // Decrypt payment payload
    public String decryptPayload(String encryptedData,
                                 SecretKey aesKey) throws Exception {
        byte[] data = Base64.getDecoder().decode(encryptedData);
        ByteBuffer buffer = ByteBuffer.wrap(data);

        byte[] iv = new byte[GCM_IV_LENGTH];
        buffer.get(iv);

        byte[] encrypted = new byte[buffer.remaining()];
        buffer.get(encrypted);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, aesKey,
                new GCMParameterSpec(GCM_TAG_LENGTH, iv));

        return new String(cipher.doFinal(encrypted));
    }

    // Encrypt AES key using RSA public key
    public String encryptAesKey(SecretKey aesKey) throws Exception {
        Cipher cipher = Cipher.getInstance(
                "RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, rsaKeyPair.getPublic());
        return Base64.getEncoder()
                .encodeToString(cipher.doFinal(aesKey.getEncoded()));
    }

    // Decrypt AES key using RSA private key
    public SecretKey decryptAesKey(String encryptedKey) throws Exception {
        Cipher cipher = Cipher.getInstance(
                "RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        cipher.init(Cipher.DECRYPT_MODE, rsaKeyPair.getPrivate());
        byte[] keyBytes = cipher.doFinal(
                Base64.getDecoder().decode(encryptedKey));
        return new SecretKeySpec(keyBytes, "AES");
    }

    // Generate fresh AES-256 key
    public SecretKey generateAesKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256);
        return keyGen.generateKey();
    }

    // Generate SHA-256 hash for deduplication
    public String generateHash(String data)
            throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data.getBytes());
        return Base64.getEncoder().encodeToString(hash);
    }
}