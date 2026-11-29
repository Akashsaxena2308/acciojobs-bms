package com.acciojobs.bookmyshow.repository;

import com.acciojobs.bookmyshow.entity.BmsShow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BmsShowRepository extends JpaRepository<BmsShow, Long> {
    List<BmsShow> findByMovieIdOrderByStartsAtAscIdAsc(long movieId);
}
