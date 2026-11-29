package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.BmsShowSeat;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BmsShowSeatRepository extends JpaRepository<BmsShowSeat, Long> {

    @EntityGraph(attributePaths = "physicalSeat")
    List<BmsShowSeat> findByShowIdOrderByPhysicalSeatLabelAsc(long showId);

    @Query(value = "SELECT COUNT(*) FROM bms_show_seat WHERE show_id = :showId AND status = 'AVAILABLE'", nativeQuery = true)
    long countAvailable(@Param("showId") long showId);
}
