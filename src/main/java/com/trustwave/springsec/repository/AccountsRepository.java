package com.trustwave.springsec.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import com.trustwave.springsec.entity.Accounts;


@Repository
public interface AccountsRepository extends CrudRepository<Accounts, Long> {

  Accounts findByCustomerId(Long customerId);
}
