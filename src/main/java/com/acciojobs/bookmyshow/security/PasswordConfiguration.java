package com.acciojobs.bookmyshow.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfiguration {

    @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder(12);
    }
}

// USER  --> name, email, password
// Account  --- Customer
// CUSTOMER --> name , email --> id (primary key)
// ACCOUNT --> customer id + hash (password encoder)
