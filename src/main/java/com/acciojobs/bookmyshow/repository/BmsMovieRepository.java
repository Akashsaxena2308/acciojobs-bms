package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.BmsMovie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BmsMovieRepository extends JpaRepository<BmsMovie, Long> {
    List<BmsMovie> findAllByOrderByTitleAscIdAsc();
}
