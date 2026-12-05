package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.BmsShow;
import com.acciojobs.bookmyshow.entity.BmsShowSeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BmsShowSeatRepository extends JpaRepository<BmsShowSeat, Long> {

    @EntityGraph(attributePaths = "physicalSeat")
    List<BmsShowSeat> findByShowIdOrderByPhysicalSeatLabelAsc(long showId);

    @Query(value = "SELECT COUNT(*) FROM bms_show_seat WHERE show_id = :showId AND status = 'AVAILABLE'", nativeQuery = true)
    long countAvailable(@Param("showId") long showId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM BmsShowSeat s WHERE s.id = :seatId AND s.show.id = :showId")
    Optional<BmsShowSeat> findForUpdate(@Param("showId") long showId, @Param("seatId") long seatId);

}
