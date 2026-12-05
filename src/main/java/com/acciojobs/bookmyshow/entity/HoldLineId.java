package com.acciojobs.bookmyshow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class HoldLineId {

    @Column(length = 36, columnDefinition = "CHAR(36)")
    private String ref;

    @Column(name = "seat_id")
    private long seatId;
}
