package com.acciojobs.bookmyshow.security;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class BmsSecurity {

    //JWT TOKEN
    // SECURITY KEY
    @Bean
    SecretKey jwtKey(@Value("${BMS_JWT_SECRET_BASE64}") String encoded){
        byte[] key = Base64.getDecoder().decode(encoded);
        if(key.length < 32){
            throw new IllegalArgumentException
                    ("BASE 64 SECRET KEY should be atleast 32 bytes.");
        }
        return new SecretKeySpec(key, "HmacSHA256");
    }

    //ENCODER
    @Bean
    JwtEncoder jwtEncoder(SecretKey key){
        return NimbusJwtEncoder
                .withSecretKey(key)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }
    //DECODER
    @Bean
    JwtDecoder jwtDecoder(SecretKey key){
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("bookmyshow"));

        return decoder;
    }


    // VALIDATIONS
    // LOGIN AND CUSTOMER REGISTRATION --> PUBLIC
    // MOVIES, SHOW SEATS --> GET --> ALLOWED
    // BOOKING, HOLD --> AUTHENTICATED
    // MOVIES, THEATRE, SHOWS --> POST --> ADMIN
    @Bean
    SecurityFilterChain useToken(HttpSecurity http){
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();

        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter jwt = new JwtAuthenticationConverter();
        jwt.setJwtGrantedAuthoritiesConverter(roles);

        return http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(routes -> routes
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/cinema/**", "/swagger-ui.html", "/swagger-ui/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/bms/auth/login", "/bms/customer", "/bms/chat").permitAll()
                        .requestMatchers(HttpMethod.GET, "/bms/movies", "/bms/movies/*",
                                "/bms/theatre/*", "/bms/shows", "/bms/shows/*/seat").permitAll()
                        .requestMatchers(HttpMethod.POST, "/bms/movies",  "/bms/theatre",  "/bms/theatres/*/layout",
                                "/bms/schedule").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/bms/customer/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/bms/shows/*/holds").authenticated()
                        .requestMatchers("/bms/bookings", "/bms/bookings/**").authenticated()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(resource -> resource.jwt(
                        config -> config.jwtAuthenticationConverter(jwt)
                ))
                .build();
    }

}
