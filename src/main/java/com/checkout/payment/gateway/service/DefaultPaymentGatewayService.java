package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.Payment;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.repository.InMemoryPaymentsRepository;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DefaultPaymentGatewayService implements PaymentGatewayService {

  private static final Logger LOG = LoggerFactory.getLogger(DefaultPaymentGatewayService.class);

  private final InMemoryPaymentsRepository paymentsRepository;

  public DefaultPaymentGatewayService(InMemoryPaymentsRepository paymentsRepository) {
    this.paymentsRepository = paymentsRepository;
  }

  public GetPaymentResponse getPaymentById(UUID id) {
    LOG.debug("Requesting access to to payment with ID {}", id);
    Payment payment = paymentsRepository.get(id).orElseThrow(() -> new EventProcessingException("Invalid ID"));

    throw new UnsupportedOperationException("TODO");
  }

  public UUID processPayment(PostPaymentRequest paymentRequest) {
    return UUID.randomUUID();
  }
}
