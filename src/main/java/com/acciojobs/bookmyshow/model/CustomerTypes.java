package com.acciojobs.bookmyshow.model;

import com.acciojobs.bookmyshow.entity.BmsCustomer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CustomerTypes {

    //Controller Input
    public record Input(@NotBlank @Size(max=120) String name,
                       @NotBlank @Email @Size(max=120) String email,
                       @NotBlank @Size(max = 72) String password){

    }

    //View --> Response
    //Controller --> Service --> Repository --> Entity
    public record View(Long id,
                       String name,
                       String email){
        public static View from(BmsCustomer customer){
            return new View(customer.getId(), customer.getName(), customer.getEmail());
        }
    }
}
