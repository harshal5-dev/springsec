package com.trustwave.springsec.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import com.trustwave.springsec.entity.Cards;

@Repository
public interface CardsRepository extends CrudRepository<Cards, Long> {

  List<Cards> findByCustomerId(Long customerId);

}
