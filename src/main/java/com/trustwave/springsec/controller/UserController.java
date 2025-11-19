package com.trustwave.springsec.controller;

import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.crypto.SecretKey;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.trustwave.springsec.constants.ApplicationConstants;
import com.trustwave.springsec.dto.LoginRequest;
import com.trustwave.springsec.dto.LoginResponse;
import com.trustwave.springsec.entity.Customer;
import com.trustwave.springsec.repository.CustomerRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;



@RestController
@RequiredArgsConstructor
public class UserController {

  private final CustomerRepository customerRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final Environment environment;

  @PostMapping("/register")
  public ResponseEntity<String> registerUser(@RequestBody Customer customer) {

    try {
      String encodedPassword = passwordEncoder.encode(customer.getPwd());
      customer.setPwd(encodedPassword);
      customer.setCreateDt(new Date(System.currentTimeMillis()));
      Customer newCustomer = customerRepository.save(customer);

      if (newCustomer.getId() > 0) {
        return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully with");
      } else {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User registration failed.");
      }

    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body("An error occurred during registration." + e.getMessage());
    }
  }

  @GetMapping("/user")
  public Customer getUserDetailsAfterLogin(Authentication authentication) {
    Optional<Customer> customer = customerRepository.findByEmail(authentication.getName());
    return customer.orElse(null);
  }

  @PostMapping("/apiLogin")
  public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
    String jwt = "";

    Authentication authentication = UsernamePasswordAuthenticationToken
        .unauthenticated(loginRequest.username(), loginRequest.password());

    Authentication authenticated = authenticationManager.authenticate(authentication);

    if (authenticated != null && authenticated.isAuthenticated()) {
      if (environment != null) {
        String jwtSecret = environment.getProperty(ApplicationConstants.JWT_SECRET,
            ApplicationConstants.JWT_SECRET_DEFAULT_VALUE);

        SecretKey secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));

        jwt = Jwts.builder().issuer("Trust Wave").subject("JWT Token")
            .claim("username", authenticated.getName())
            .claim("authorities",
                authenticated.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                    .collect(Collectors.joining(",")))
            .issuedAt(new java.util.Date())
            .expiration(new java.util.Date(new java.util.Date().getTime() + 30000000))
            .signWith(secretKey).compact();
      }
    }

    return ResponseEntity.status(HttpStatus.OK).header(ApplicationConstants.JWT_HEADER, jwt)
        .body(new LoginResponse(HttpStatus.OK.getReasonPhrase(), jwt));
  }

}
