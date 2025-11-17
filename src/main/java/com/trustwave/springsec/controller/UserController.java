package com.trustwave.springsec.controller;

import java.sql.Date;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.trustwave.springsec.entity.Customer;
import com.trustwave.springsec.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;


@RestController
@RequiredArgsConstructor
public class UserController {

  private final CustomerRepository customerRepository;
  private final PasswordEncoder passwordEncoder;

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

}
