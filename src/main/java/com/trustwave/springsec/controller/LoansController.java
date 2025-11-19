package com.trustwave.springsec.controller;

import java.util.List;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.trustwave.springsec.entity.Loans;
import com.trustwave.springsec.repository.LoanRepository;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class LoansController {

  private final LoanRepository loansRepository;

  @GetMapping("/myLoans")
  @PostAuthorize("hasRole('USER')")
  public List<Loans> getLoanDetails(@RequestParam(required = true) Long customerId) {
    if (customerId == null) {
      return null;
    }
    return loansRepository.findByCustomerIdOrderByStartDtDesc(customerId);
  }
}
