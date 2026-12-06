package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.HoldLine;
import com.acciojobs.bookmyshow.entity.HoldLineId;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HoldingLineRepository extends JpaRepository<HoldLine, HoldLineId> {

    @EntityGraph(attributePaths = "showSeat.physicalSeat")
    List<HoldLine> findByIdRefAndBookingCustomerIdOrderByIdSeatIdAsc(String ref, long customerId);
}
