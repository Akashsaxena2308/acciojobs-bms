package com.acciojobs.bookmyshow.support.tool;

import com.acciojobs.bookmyshow.model.MovieTypes;
import com.acciojobs.bookmyshow.service.BmsMovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ShowTimeTools {

    private final BmsMovieService movies;

    @Tool(description = "List all movie titles in Bookmyshow Catalogue. Use for general movie listings without a title.")
    public List<MovieTypes.View> listMovies(){
        return movies.list();
    }
}
