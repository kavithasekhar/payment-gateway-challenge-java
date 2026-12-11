package com.checkout.payment.gateway.client;

import com.checkout.payment.gateway.model.BankRequest;
import com.checkout.payment.gateway.model.BankResponse;

public class DefaultAcquiringBankClient implements AcquiringBankClient {

  @Override
  public BankResponse processPayment(BankRequest bankRequest) {
    throw new UnsupportedOperationException();
  }
}
