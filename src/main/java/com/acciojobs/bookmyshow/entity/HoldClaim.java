package com.acciojobs.bookmyshow.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bms_claim")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class HoldClaim {

    @Id
    @Column(name = "seat_id")
    private long seatId;

    @Column(nullable = false, length = 36, columnDefinition = "CHAR(36)")
    private String ref;

    private Long deadline;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", insertable = false, updatable = false)
    private BmsShowSeat showSeat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ref", insertable = false, updatable = false)
    private HoldBooking booking;

    public HoldClaim(long seatId, String ref, long deadline){
        this.seatId = seatId;
        this.ref = ref;
        this.deadline = deadline;
    }
}
