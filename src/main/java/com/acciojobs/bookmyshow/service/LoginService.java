package com.acciojobs.bookmyshow.service;

import com.acciojobs.bookmyshow.entity.BmsAccount;
import com.acciojobs.bookmyshow.entity.BmsCustomer;
import com.acciojobs.bookmyshow.model.LoginTypes;
import com.acciojobs.bookmyshow.repository.BmsAccountRepository;
import com.acciojobs.bookmyshow.repository.BmsCustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoginService {

    // SERVICE --> LOGIN SERVICE
    // EMAIL AND PASSWORD
    // GET CUST ID by EMAIL
    // CUST ID --> GET HASH
    // BYCRPT --> to AUTHENTICATE PASSWORD
    // INCORRECT --> 401 -- INVALID CREDENTIAL
    // CORRECT --> 200 --> JWT TOKEN / EXPIRE

    private final BmsCustomerRepository customerRepository;
    private final BmsAccountRepository accountRepository;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;

    public LoginTypes.Response login(LoginTypes.Request input){
        List<BmsCustomer> cust = customerRepository.findAllByEmailIgnoreCase(input.email());
        if(cust.size()!=1){ //0 | >1
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        BmsAccount account = accountRepository.findById(cust.getFirst().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if(input.password().getBytes(StandardCharsets.UTF_8).length > 72
                || !(encoder.matches(input.password(), account.getPasswordHash()))){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        String role = account.isAdmin() ? "ADMIN" : "USER";
        Instant now = Instant.now();
        long lifetime = 1800;

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("bookmyshow")
                .subject(String.valueOf(account.getCustomerId()))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(lifetime))
                .claim("roles", List.of(role))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new LoginTypes.Response(token, lifetime);
    }

}
