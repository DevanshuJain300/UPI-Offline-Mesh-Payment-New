package com.demo.upimesh.repository;

import com.demo.upimesh.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Author: Devanshu Jain (DJ)
 * Database operations for Transaction
 */
public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByPacketHash(String packetHash);
}