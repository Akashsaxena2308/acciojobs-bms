package com.acciojobs.bookmyshow.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bms_theatre")
@Getter
@NoArgsConstructor
public class BmsTheatre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String city;

    public BmsTheatre(String name, String city){
        this.name = name;
        this.city = city;
    }
}
