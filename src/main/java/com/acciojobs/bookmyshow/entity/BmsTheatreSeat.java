package com.acciojobs.bookmyshow.entity;

import com.acciojobs.bookmyshow.enums.SeatTier;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bms_theatre_seat")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BmsTheatreSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 8)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private SeatTier tier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "theatre_id", nullable = false)
    private BmsTheatre theatre;

    public BmsTheatreSeat(String label, SeatTier tier, BmsTheatre theatre){
        this.label = label;
        this.tier = tier;
        this.theatre = theatre;
    }
}
