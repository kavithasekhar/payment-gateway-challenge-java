package com.checkout.payment.gateway.mapper;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.Payment;
import org.junit.jupiter.api.Test;
import java.time.YearMonth;
import java.util.Currency;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PaymentDtoMapperTest {

  @Test
  void whenPaymentWithIdExistThenCorrectMappedResponseIsReturned() {
    PaymentDtoMapper mapper = new PaymentDtoMapper();

    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1234;
    int expiryMonth = YearMonth.now().getMonthValue();
    int expiryYear = YearMonth.now().plusYears(1).getYear();
    String currencyCode = "GBP";
    int amount = 1000;
    Payment payment = Payment.create(status, cardNumberLastFour, expiryMonth, expiryYear,
        Currency.getInstance(currencyCode), amount);
    UUID id = payment.id();

    GetPaymentResponse actualResponse = mapper.toGetPaymentResponse(payment);

    assertNotNull(actualResponse);
    assertEquals(id, actualResponse.id());
    assertEquals(status, actualResponse.status());
    assertEquals(cardNumberLastFour, actualResponse.cardNumberLastFour());
    assertEquals(expiryMonth, actualResponse.expiryMonth());
    assertEquals(expiryYear, actualResponse.expiryYear());
    assertEquals(currencyCode, actualResponse.currency());
    assertEquals(amount, actualResponse.amount());
  }


}
