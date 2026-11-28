package com.acciojobs.bookmyshow.service;

import com.acciojobs.bookmyshow.entity.BmsTheatre;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.TheatreTypes;
import com.acciojobs.bookmyshow.repository.BmsTheatreRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class TheatreService {

    private final BmsTheatreRepository repository;

    public TheatreTypes.View create(TheatreTypes.Input input){
        BmsTheatre theatre = new BmsTheatre(input.name().strip(),
                input.city().strip());

        return TheatreTypes.View.from(repository.save(theatre));
    }

    public TheatreTypes.View get(long id){
        return TheatreTypes.View.from(repository.findById(id)
                .orElseThrow(() -> new BmsMissing("Theatre not found!")));
    }
}
