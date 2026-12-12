package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.client.AcquiringBankClient;
import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.mapper.PaymentDtoMapper;
import com.checkout.payment.gateway.model.BankRequest;
import com.checkout.payment.gateway.model.BankResponse;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.Payment;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import com.checkout.payment.gateway.validation.PaymentRequestValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.YearMonth;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultPaymentGatewayServiceTest {

  @Mock
  PaymentsRepository paymentsRepository;

  @Mock
  AcquiringBankClient acquiringBankClient;

  @Mock
  PaymentDtoMapper paymentDtoMapper;

  @Mock
  PaymentRequestValidator paymentRequestValidator;

  @InjectMocks
  DefaultPaymentGatewayService defaultPaymentGatewayService;

  @Test
  void whenPaymentWithIdExistDuringGetThenCorrectPaymentIsReturned() {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1234;
    int expiryMonth = YearMonth.now().getMonthValue();
    int expiryYear = YearMonth.now().plusYears(1).getYear();
    String currencyCode = "GBP";
    int amount = 1000;
    Payment payment = Payment.create(status, cardNumberLastFour, expiryMonth, expiryYear,
        getCurrency(currencyCode), amount);
    UUID id = payment.id();

    GetPaymentResponse expectedResponse = new GetPaymentResponse(id, status, cardNumberLastFour,
        expiryMonth, expiryYear, currencyCode, amount);

    when(paymentsRepository.get(id)).thenReturn(Optional.of(payment));
    when(paymentDtoMapper.toGetPaymentResponse(payment)).thenReturn(expectedResponse);

    GetPaymentResponse actualResponse = defaultPaymentGatewayService.getPaymentById(id);

    assertNotNull(actualResponse);
    assertEquals(expectedResponse, actualResponse);
  }

  @Test
  void whenPaymentWithIdDoesNotExistDuringGetThenEventProcessingExceptionIsThrown() {
    UUID id = UUID.randomUUID();

    when(paymentsRepository.get(id)).thenReturn(Optional.empty());

    EventProcessingException exception = assertThrows(EventProcessingException.class,
        () -> defaultPaymentGatewayService.getPaymentById(id));

    assertNotNull(exception);
    assertEquals("Invalid ID", exception.getMessage());
  }

  @ParameterizedTest
  @ValueSource(booleans={true, false})
  void whenNewPaymentRequestIsSubmittedThenPaymentIsProcessed(boolean authorized) {
    String cardNumber = "1234567890122346";
    int expiryMonth = YearMonth.now().getMonthValue();
    int expiryYear = YearMonth.now().plusYears(1).getYear();
    String currencyCode = "GBP";
    int amount = 1000;
    String cvv = "123";

    PostPaymentRequest paymentRequest = new PostPaymentRequest(cardNumber, expiryMonth, expiryYear,
        currencyCode, amount, cvv);
    BankRequest bankRequest = new BankRequest(cardNumber, getExpiryDate(expiryMonth, expiryYear),
        currencyCode, amount, cvv);
    BankResponse bankResponse = new BankResponse(authorized, "1244567");
    Payment payment = Payment.create(getStatus(authorized), getCardNumberLastFour(cardNumber),
        expiryMonth, expiryYear, getCurrency(currencyCode), amount);
    PostPaymentResponse expectedResponse = new PostPaymentResponse(payment.id(), getStatus(authorized),
        getCardNumberLastFour(cardNumber), expiryMonth, expiryYear, currencyCode, amount);

    when(paymentDtoMapper.fromPostPaymentRequest(paymentRequest)).thenReturn(bankRequest);
    when(acquiringBankClient.processPayment(bankRequest)).thenReturn(bankResponse);
    when(paymentDtoMapper.toPayment(paymentRequest, bankResponse)).thenReturn(payment);
    when(paymentDtoMapper.toPostPaymentResponse(payment)).thenReturn(expectedResponse);

    PostPaymentResponse actualResponse = defaultPaymentGatewayService.processPayment(paymentRequest);

    assertNotNull(actualResponse);
    verify(paymentRequestValidator).validate(paymentRequest);
    verify(paymentsRepository).add(payment);

    assertEquals(expectedResponse, actualResponse);
  }

  private String getExpiryDate(int expiryMonth, int expiryYear) {
    return String.format("%d/%d", expiryMonth, expiryYear);
  }

  private Currency getCurrency(String currencyCode) {
    return Currency.getInstance(currencyCode);
  }

  private int getCardNumberLastFour(String cardNumber) {
    int length = cardNumber.length();
    return Integer.parseInt(cardNumber.substring(length-4));
  }

  private PaymentStatus getStatus(boolean authorized) {
    return authorized? PaymentStatus.AUTHORIZED: PaymentStatus.DECLINED;
  }

}
