package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.mapper.PaymentDtoMapper;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.Payment;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import java.time.YearMonth;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class DefaultPaymentGatewayServiceTest {

  @Mock
  PaymentsRepository paymentsRepository;

  @Spy
  PaymentDtoMapper paymentDtoMapper = new PaymentDtoMapper();

  @InjectMocks
  DefaultPaymentGatewayService defaultPaymentGatewayService;

  @Test
  void whenPaymentWithIdExistThenCorrectPaymentIsReturned() {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1234;
    int expiryMonth = YearMonth.now().getMonthValue();
    int expiryYear = YearMonth.now().plusYears(1).getYear();
    String currencyCode = "GBP";
    int amount = 1000;
    Payment payment = Payment.create(status, cardNumberLastFour, expiryMonth, expiryYear,
        Currency.getInstance(currencyCode), amount);
    UUID id = payment.id();

    when(paymentsRepository.get(id)).thenReturn(Optional.of(payment));

    GetPaymentResponse actualResponse = defaultPaymentGatewayService.getPaymentById(id);

    assertNotNull(actualResponse);
    assertEquals(id, actualResponse.id());
    assertEquals(status, actualResponse.status());
    assertEquals(cardNumberLastFour, actualResponse.cardNumberLastFour());
    assertEquals(expiryMonth, actualResponse.expiryMonth());
    assertEquals(expiryYear, actualResponse.expiryYear());
    assertEquals(currencyCode, actualResponse.currency());
    assertEquals(amount, actualResponse.amount());
  }

  @Test
  void whenPaymentWithIdDoesNotExistThenEventProcessingExceptionIsThrown() {
    UUID id = UUID.randomUUID();

    when(paymentsRepository.get(id)).thenReturn(Optional.empty());

    EventProcessingException exception = assertThrows(EventProcessingException.class,
        () -> defaultPaymentGatewayService.getPaymentById(id));

    assertNotNull(exception);
    assertEquals("Invalid ID", exception.getMessage());
  }
}
