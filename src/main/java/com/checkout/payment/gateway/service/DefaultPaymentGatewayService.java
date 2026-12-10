package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.mapper.PaymentDtoMapper;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.Payment;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.repository.InMemoryPaymentsRepository;
import java.util.UUID;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DefaultPaymentGatewayService implements PaymentGatewayService {

  private static final Logger LOG = LoggerFactory.getLogger(DefaultPaymentGatewayService.class);

  private final PaymentsRepository paymentsRepository;

  private final PaymentDtoMapper paymentDtoMapper;

  public DefaultPaymentGatewayService(PaymentsRepository paymentsRepository, PaymentDtoMapper paymentDtoMapper) {
    this.paymentsRepository = paymentsRepository;
    this.paymentDtoMapper = paymentDtoMapper;
  }

  public GetPaymentResponse getPaymentById(UUID id) {
    LOG.debug("Requesting access to payment with ID {}", id);
    return paymentsRepository.get(id)
        .map(paymentDtoMapper::toGetPaymentResponse)
        .orElseThrow(() -> new EventProcessingException("Invalid ID"));
  }

  public UUID processPayment(PostPaymentRequest paymentRequest) {
    return UUID.randomUUID();
  }
}
