package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.BmsTheatreSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BmsTheatreSeatRepository extends JpaRepository<BmsTheatreSeat, Long> {
    List<BmsTheatreSeat> findByTheatreIdOrderByLabelAsc(long theatreId);
}
