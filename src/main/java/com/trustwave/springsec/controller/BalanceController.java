package com.trustwave.springsec.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.trustwave.springsec.entity.AccountTransactions;
import com.trustwave.springsec.repository.AccountTransactionsRepository;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class BalanceController {

  private final AccountTransactionsRepository accountTransactionsRepository;

  @GetMapping("/myBalance")
  public List<AccountTransactions> getBalanceDetails(
      @RequestParam(required = true) Long customerId) {
    if (customerId == null) {
      return null;
    }
    return accountTransactionsRepository.findByCustomerIdOrderByTransactionDtDesc(customerId);
  }
}
