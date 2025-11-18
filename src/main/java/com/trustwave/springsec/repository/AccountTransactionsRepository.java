package com.trustwave.springsec.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import com.trustwave.springsec.entity.AccountTransactions;

@Repository
public interface AccountTransactionsRepository extends CrudRepository<AccountTransactions, String> {

  List<AccountTransactions> findByCustomerIdOrderByTransactionDtDesc(long customerId);

}
