package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.HoldClaim;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.cdi.JpaRepositoryExtension;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface HoldClaimRepository extends JpaRepository<HoldClaim, Long> {

    // DELETE ANY EXPIRED CLAIMS
    @Modifying
    @Query(value = "DELETE FROM HoldClaim c WHERE c.seatId = :seatId AND c.deadline IS NOT NULL AND c.deadline <= :now")
    void deleteExpired(@Param("seatId") long seatId, @Param("now") long now);

    // FINDING CLAIMS FOR UPDATES
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT c FROM HoldClaim c WHERE c.seatId = :seatId")
    Optional<HoldClaim> findForUpdate(@Param("seatId") long seatId);

    // List of CLAIMS --> For list of seat ids
    List<HoldClaim> findBySeatIdIn(Collection<Long> seatIds);

    //SETS DEADLINE TO NULL FOR ALL HELD SEATS
    @Modifying
    @Query(value = "UPDATE bms_claim SET deadline = NULL WHERE seat_id = :seatId AND ref = :ref AND deadline > UNIX_TIMESTAMP(NOW(3))*1000",
    nativeQuery = true)
    int confirmActiveClaim(@Param("seatId") long seatId, @Param("ref") String ref);

    Optional<HoldClaim> findByRef(String ref);

    void deleteBySeatIdAndRef(long seatId, String ref);
}
