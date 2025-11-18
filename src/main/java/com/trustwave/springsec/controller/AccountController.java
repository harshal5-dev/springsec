package com.trustwave.springsec.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.trustwave.springsec.entity.Accounts;
import com.trustwave.springsec.repository.AccountsRepository;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AccountController {

  private final AccountsRepository accountsRepository;

  @GetMapping("/myAccount")
  public Accounts getAccountDetails(@RequestParam(required = true) Long customerId) {
    if (customerId == null) {
      return null;
    }
    return accountsRepository.findByCustomerId(customerId).orElse(null);
  }
}
