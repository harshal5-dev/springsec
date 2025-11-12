package com.trustwave.springsec.repository;

import com.trustwave.springsec.entity.Customer;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends CrudRepository<Customer, Long> {

  Optional<Customer> findByEmail(String email);
}
