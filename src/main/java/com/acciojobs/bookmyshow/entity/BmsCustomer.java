package com.acciojobs.bookmyshow.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bms_customer")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BmsCustomer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    public BmsCustomer(String name, String email){
        this.name = name;
        this.email = email;
    }
}
