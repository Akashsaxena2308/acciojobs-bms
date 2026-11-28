package com.acciojobs.bookmyshow.model;

import com.acciojobs.bookmyshow.entity.BmsTheatre;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TheatreTypes {

    public record Input(@NotBlank @Size(max=100) String name,
                        @NotBlank @Size(max=100) String city){

    }

    public record View(long id,
                       String name,
                       String city){
        public static View from(BmsTheatre theatre){
            return new View(theatre.getId(), theatre.getName(), theatre.getCity());
        }
    }
}
