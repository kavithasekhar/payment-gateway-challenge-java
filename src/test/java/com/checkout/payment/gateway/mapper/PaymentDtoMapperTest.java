package com.checkout.payment.gateway.mapper;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.BankRequest;
import com.checkout.payment.gateway.model.BankResponse;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.Payment;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.time.YearMonth;
import java.util.Currency;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PaymentDtoMapperTest {
  private final PaymentDtoMapper mapper = new PaymentDtoMapper();

  @Test
  void whenPaymentWithIdExistThenCorrectMappedGetPaymentResponseIsReturned() {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1234;
    YearMonth nextYear = YearMonth.now().plusYears(1);
    int expiryMonth = nextYear.getMonthValue();
    int expiryYear = nextYear.getYear();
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

  @Test
  void whenPaymentRequestIsGivenThenCorrectMappedBankRequestIsReturned() {
    String cardNumber = "1234567890123451";
    YearMonth nextYear = YearMonth.now().plusYears(1);
    int expiryMonth = nextYear.getMonthValue();
    int expiryYear = nextYear.getYear();
    String currencyCode = "GBP";
    int amount = 1000;
    String cvv = "345";

    PostPaymentRequest postPaymentRequest = new PostPaymentRequest(cardNumber, expiryMonth,
        expiryYear, currencyCode, amount, cvv);

    BankRequest bankRequest = mapper.fromPostPaymentRequest(postPaymentRequest);

    assertNotNull(bankRequest);
    assertEquals(cardNumber, bankRequest.cardNumber());
    assertEquals(postPaymentRequest.getExpiryDate(), bankRequest.expiryDate());
    assertEquals(currencyCode, bankRequest.currency());
    assertEquals(amount, bankRequest.amount());
    assertEquals(cvv, bankRequest.cvv());
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void whenPaymentRequestAndBankResponseAreGivenThenCorrectMappedPaymentIsReturned(boolean authorized) {
    String cardNumber = "1234567890123451";
    YearMonth nextYear = YearMonth.now().plusYears(1);
    int expiryMonth = nextYear.getMonthValue();
    int expiryYear = nextYear.getYear();
    String currencyCode = "GBP";
    int amount = 1000;
    String cvv = "345";
    String authorizationCode = "123456677";

    int cardNumberLastFour = 3451;
    Currency currency = Currency.getInstance(currencyCode);

    PostPaymentRequest postPaymentRequest = new PostPaymentRequest(cardNumber, expiryMonth,
        expiryYear, currencyCode, amount, cvv);
    BankResponse bankResponse = new BankResponse(authorized, authorizationCode);

    Payment payment = mapper.toPayment(postPaymentRequest, bankResponse);

    assertNotNull(payment);
    assertNotNull(payment.id());
    assertEquals(getStatus(authorized), payment.status());
    assertEquals(cardNumberLastFour, payment.cardNumberLastFour());
    assertEquals(expiryMonth, payment.expiryMonth());
    assertEquals(expiryYear, payment.expiryYear());
    assertEquals(currency, payment.currency());
    assertEquals(amount, payment.amount());
  }

  private PaymentStatus getStatus(boolean authorized) {
    return authorized? PaymentStatus.AUTHORIZED: PaymentStatus.DECLINED;
  }

  @Test
  void whenPaymentWithIdExistThenCorrectMappedPostPaymentResponseIsReturned() {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1234;
    YearMonth nextYear = YearMonth.now().plusYears(1);
    int expiryMonth = nextYear.getMonthValue();
    int expiryYear = nextYear.getYear();
    String currencyCode = "GBP";
    int amount = 1000;
    Payment payment = Payment.create(status, cardNumberLastFour, expiryMonth, expiryYear,
        Currency.getInstance(currencyCode), amount);
    UUID id = payment.id();

    PostPaymentResponse actualResponse = mapper.toPostPaymentResponse(payment);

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
