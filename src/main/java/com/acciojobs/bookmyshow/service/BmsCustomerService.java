package com.acciojobs.bookmyshow.service;

import com.acciojobs.bookmyshow.entity.BmsCustomer;
import com.acciojobs.bookmyshow.exception.BmsConflict;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.CustomerTypes;
import com.acciojobs.bookmyshow.repository.BmsCustomerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class BmsCustomerService {

    private final BmsCustomerRepository repository;

    public CustomerTypes.View create(CustomerTypes.Input input){
        String email = input.email().strip().toLowerCase(Locale.ROOT);

        if(repository.existsByEmail(email)){
            throw new BmsConflict("Email already in use!");
        }

        BmsCustomer cust = new BmsCustomer(input.name().strip(), email);

        return CustomerTypes.View.from(repository.save(cust));
    }

    public CustomerTypes.View get(long id){
        return CustomerTypes.View.from(
                repository.findById(id)
                        .orElseThrow(() -> new BmsMissing("Customer not found!")
                        )
                );
    }
}
