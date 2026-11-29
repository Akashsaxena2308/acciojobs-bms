package com.acciojobs.bookmyshow.service;

import com.acciojobs.bookmyshow.entity.BmsTheatre;
import com.acciojobs.bookmyshow.entity.BmsTheatreSeat;
import com.acciojobs.bookmyshow.enums.SeatTier;
import com.acciojobs.bookmyshow.exception.BmsConflict;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.LayoutSeatView;
import com.acciojobs.bookmyshow.repository.BmsTheatreRepository;
import com.acciojobs.bookmyshow.repository.BmsTheatreSeatRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LayoutService {

    private final BmsTheatreRepository theatres;
    private final BmsTheatreSeatRepository seats;

    public List<LayoutSeatView> initialize(long theatreId){

        BmsTheatre theatre = theatres.findById(theatreId)
                .orElseThrow(() -> new BmsMissing("Theatre not found!"));

        if(!seats.findByTheatreIdOrderByLabelAsc(theatreId).isEmpty()){
            throw new BmsConflict("Layout already exists!");
        }

        List<LayoutSeatView> result = new ArrayList<>();

        for(String row : List.of("A", "B", "C", "D")){
            SeatTier tier = (row.equals("A") ||  row.equals("B")) ? SeatTier.STANDARD
                    : SeatTier.PREMIUM;

            for(int number = 1; number<=8; number++){
                BmsTheatreSeat seat = seats.save(new BmsTheatreSeat(row + number, tier, theatre));
                result.add(LayoutSeatView.from(seat));
            }
        }

        return result;
    }
}
