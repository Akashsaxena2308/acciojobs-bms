package com.acciojobs.bookmyshow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bms_account")
@NoArgsConstructor
@Getter
public class BmsAccount {

    @Id
    @Column(name = "customer_id")
    private long customerId;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "is_admin", nullable = false)
    private boolean admin;

    public BmsAccount(Long customerId, String passwordHash, boolean admin){
        this.customerId = customerId;
        this.passwordHash = passwordHash;
        this.admin = admin;
    }
}
