package com.acciojobs.bookmyshow.service;

import com.acciojobs.bookmyshow.entity.BmsMovie;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.MovieTypes;
import com.acciojobs.bookmyshow.repository.BmsMovieRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BmsMovieService {

    private final BmsMovieRepository movies;

    public MovieTypes.View create(MovieTypes.Input input){
        BmsMovie movie = new BmsMovie(input.title(), input.durationMinutes());

        return MovieTypes.View.from(movies.save(movie));
    }

    public MovieTypes.View get(long id){
        BmsMovie movie = movies.findById(id)
                .orElseThrow(() -> new BmsMissing("Movie not found!"));

        return MovieTypes.View.from(movie);
    }

    public List<MovieTypes.View> list(){
        List<BmsMovie> movieList = movies.findAllByOrderByTitleAscIdAsc();
        List<MovieTypes.View> results = new ArrayList<>();

        for(BmsMovie movie : movieList){
            results.add(MovieTypes.View.from(movie));
        }

        return results;
    }
}
