package com.trustwave.springsec.entity;

import java.sql.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "loans")
public class Loans {

  @Id
  @Column(name = "loan_number")
  private Long loanNumber;

  @Column(name = "customer_id")
  private Long customerId;

  @Column(name = "start_dt")
  private Date startDt;

  @Column(name = "loan_type")
  private String loanType;

  @Column(name = "total_loan")
  private Double totalLoan;

  @Column(name = "amount_paid")
  private Double amountPaid;

  @Column(name = "outstanding_amount")
  private Double outstandingAmount;

  @Column(name = "create_dt")
  private Date createDt;
}
