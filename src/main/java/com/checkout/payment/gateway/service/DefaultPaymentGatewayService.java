package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.client.AcquiringBankClient;
import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.exception.InvalidPaymentRequestException;
import com.checkout.payment.gateway.mapper.PaymentDtoMapper;
import com.checkout.payment.gateway.model.BankRequest;
import com.checkout.payment.gateway.model.BankResponse;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.Payment;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import java.util.UUID;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import com.checkout.payment.gateway.validation.PaymentRequestValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DefaultPaymentGatewayService implements PaymentGatewayService {

  private static final Logger LOG = LoggerFactory.getLogger(DefaultPaymentGatewayService.class);

  private final PaymentsRepository paymentsRepository;

  private final PaymentDtoMapper paymentDtoMapper;

  private final AcquiringBankClient acquiringBankClient;

  private final PaymentRequestValidator paymentRequestValidator;

  public DefaultPaymentGatewayService(PaymentsRepository paymentsRepository,
      PaymentDtoMapper paymentDtoMapper, AcquiringBankClient acquiringBankClient, PaymentRequestValidator paymentRequestValidator) {
    this.paymentsRepository = paymentsRepository;
    this.paymentDtoMapper = paymentDtoMapper;
    this.acquiringBankClient = acquiringBankClient;
    this.paymentRequestValidator = paymentRequestValidator;
  }

  public GetPaymentResponse getPaymentById(UUID id) {
    LOG.debug("Requesting access to payment with ID {}", id);

    if(id == null) {
      throw new InvalidPaymentRequestException("Payment ID must not be null");
    }

    GetPaymentResponse getPaymentResponse = paymentsRepository.get(id)
        .map(paymentDtoMapper::toGetPaymentResponse)
        .orElseThrow(() -> new EventProcessingException("Invalid ID"));

    LOG.debug("Retrieved Payment Response: {}", getPaymentResponse);
    return getPaymentResponse;
  }

  public PostPaymentResponse processPayment(PostPaymentRequest paymentRequest) {
    LOG.info("Processing payment request: {}", paymentRequest);

    paymentRequestValidator.validate(paymentRequest);

    BankRequest bankRequest = paymentDtoMapper.fromPostPaymentRequest(paymentRequest);
    BankResponse bankResponse = acquiringBankClient.processPayment(bankRequest);

    Payment payment = paymentDtoMapper.toPayment(paymentRequest, bankResponse);
    paymentsRepository.add(payment);
    LOG.info("Payment Saved: paymentId={}, paymentStatus={}", payment.id(), payment.status().getName());

    PostPaymentResponse postPaymentResponse = paymentDtoMapper.toPostPaymentResponse(payment);
    LOG.debug("Mapped from Payment to PostPaymentResponse: {}", postPaymentResponse);
    return postPaymentResponse;
  }
}
