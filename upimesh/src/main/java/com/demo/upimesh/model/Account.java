package com.demo.upimesh.model;

import jakarta.persistence.*;
import lombok.Data;
/**
 * Author : Devanshu Jain (DJ)
 * Represents a UPI account holderś
 * @Version enables optimistic locking
 * to prevent concurrent balance corruption
 */
@Data
@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String upiId;        // e.g. devanshu@upi

    private String holderName;
    private Double balance;

    @Version
    private Long version;        // prevents double spend
}