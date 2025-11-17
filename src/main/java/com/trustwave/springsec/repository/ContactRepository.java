package com.trustwave.springsec.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import com.trustwave.springsec.entity.Contact;

@Repository
public interface ContactRepository extends CrudRepository<Contact, String> {
}
