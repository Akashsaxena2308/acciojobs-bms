package com.acciojobs.bookmyshow.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "bms_show")
@Getter
@NoArgsConstructor
public class BmsShow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn(name = "movie_id", nullable = false)
    private BmsMovie movie;

    @ManyToOne
    @JoinColumn(name = "theatre_id", nullable = false)
    private BmsTheatre theatre;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    public BmsShow(BmsMovie movie, BmsTheatre theatre, LocalDateTime startsAt){
        this.movie = movie;
        this.theatre = theatre;
        this.startsAt = startsAt;
    }
}
