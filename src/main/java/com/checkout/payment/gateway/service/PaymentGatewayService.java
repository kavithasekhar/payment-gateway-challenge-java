package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import java.util.UUID;

public interface PaymentGatewayService {
  GetPaymentResponse getPaymentById(UUID id);

  UUID processPayment(PostPaymentRequest paymentRequest);
}
