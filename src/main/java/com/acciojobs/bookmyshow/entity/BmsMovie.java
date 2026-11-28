package com.acciojobs.bookmyshow.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bms_movie")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BmsMovie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(name = "duration_minutes" ,nullable = false)
    private int durationMinutes;

    public BmsMovie(String title, int durationMinutes){
        this.title = title;
        this.durationMinutes = durationMinutes;
    }
}
