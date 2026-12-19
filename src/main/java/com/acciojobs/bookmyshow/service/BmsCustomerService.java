package com.acciojobs.bookmyshow.service;

import com.acciojobs.bookmyshow.entity.BmsAccount;
import com.acciojobs.bookmyshow.entity.BmsCustomer;
import com.acciojobs.bookmyshow.exception.BmsConflict;
import com.acciojobs.bookmyshow.exception.BmsMissing;
import com.acciojobs.bookmyshow.model.CustomerTypes;
import com.acciojobs.bookmyshow.repository.BmsAccountRepository;
import com.acciojobs.bookmyshow.repository.BmsCustomerRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class BmsCustomerService {

    private final BmsCustomerRepository repository;
    private final BmsAccountRepository accountRepository;
    private final PasswordEncoder encoder;

    public CustomerTypes.View create(CustomerTypes.Input input){
        if (input.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be at most 72 UTF-8 bytes");
        }

        String email = input.email().strip().toLowerCase(Locale.ROOT);

        if(repository.existsByEmail(email)){
            throw new BmsConflict("Email already in use!");
        }

        //CUSTOMER --> EMAIL + NAME --> SAVE --> CUSTOMER TABLE   --> ID
        BmsCustomer cust = repository.save(new BmsCustomer(input.name().strip(), email));

        String hash = encoder.encode(input.password());
        accountRepository.save(new BmsAccount(cust.getId(), hash, false));

        return CustomerTypes.View.from(cust);
    }

    public CustomerTypes.View get(long id){
        return CustomerTypes.View.from(
                repository.findById(id)
                        .orElseThrow(() -> new BmsMissing("Customer not found!")
                        )
                );
    }
}
