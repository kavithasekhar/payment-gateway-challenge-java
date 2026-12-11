package com.checkout.payment.gateway.client;

import com.checkout.payment.gateway.model.BankRequest;
import com.checkout.payment.gateway.model.BankResponse;

public interface AcquiringBankClient {
  BankResponse processPayment(BankRequest bankRequest);
}
