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
@Table(name = "cards")
public class Cards {

  @Id
  @Column(name = "card_id")
  private Long cardId;

  @Column(name = "customer_id")
  private Long customerId;

  @Column(name = "card_number")
  private String cardNumber;

  @Column(name = "card_type")
  private String cardType;

  @Column(name = "total_limit")
  private Double totalLimit;

  @Column(name = "amount_used")
  private Double amountUsed;

  @Column(name = "available_amount")
  private Double availableAmount;

  @Column(name = "create_dt")
  private Date createDt;
}
