package com.trustwave.springsec.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.trustwave.springsec.entity.Cards;
import com.trustwave.springsec.repository.CardsRepository;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class CardsController {

  private final CardsRepository cardsRepository;

  @GetMapping("/myCards")
  public List<Cards> getCardDetails(@RequestParam(required = true) Long customerId) {
    if (customerId == null) {
      return null;
    }
    return cardsRepository.findByCustomerId(customerId);
  }
}
