package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.HoldBooking;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HoldBookingRepository extends JpaRepository<HoldBooking, String> {
    // Number of future shows
    // DATABASE TIME

    @Query(value = "SELECT COUNT(*) FROM bms_show WHERE id = :showId AND starts_at > UTC_TIMESTAMP() + INTERVAL 330 MINUTE", nativeQuery = true)
    long countFutureShows(@Param("showId") long showId);

    //MILLI SECONDS
    // UNIX TIMESTAMP  NOW --> CURRENT TIME in seconds  + NOW 3 --> PRECISION -->  3 Digits 123.000
    // 1 sec = 1000 milli s
    @Query(value = "SELECT CAST(UNIX_TIMESTAMP(NOW(3)) * 1000 AS SIGNED)", nativeQuery = true)
    long currentTimeMillis();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<HoldBooking> findByRef(String ref);

    boolean existsByRefAndCustomerId(String ref, long customerId);

    List<HoldBooking> findByCustomerIdOrderByCreatedAtDesc(long customerId);

    Optional<HoldBooking> findByRefAndCustomerId(String ref, long customerId);
}
