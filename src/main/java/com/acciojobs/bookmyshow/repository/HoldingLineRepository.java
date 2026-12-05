package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.HoldLine;
import com.acciojobs.bookmyshow.entity.HoldLineId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HoldingLineRepository extends JpaRepository<HoldLine, HoldLineId> {
}
