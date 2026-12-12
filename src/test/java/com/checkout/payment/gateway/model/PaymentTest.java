package com.checkout.payment.gateway.model;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.InvalidPaymentRequestException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import java.time.Month;
import java.time.Year;
import java.time.YearMonth;
import java.util.Currency;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentTest {

  @Test
  void whenAllInputsAreValidThenPaymentIsCreated() {
      PaymentStatus status = PaymentStatus.AUTHORIZED;
      int cardNumberLastFour = 1;
      int expiryMonth = Month.APRIL.getValue();
      int expiryYear = Year.now().plusYears(1).getValue();
      String currencyCode = "GBP";
      Currency currency = Currency.getInstance(currencyCode);
      int amount = 1000;

      Payment payment = Payment.create(status, cardNumberLastFour,
          expiryMonth, expiryYear, currency, amount);

      assertNotNull(payment);
      assertNotNull(payment.id());
      assertEquals(status, payment.status());
      assertEquals(cardNumberLastFour, payment.cardNumberLastFour());
      assertEquals(expiryMonth, payment.expiryMonth());
      assertEquals(expiryYear, payment.expiryYear());
      assertEquals(currencyCode, payment.currency().getCurrencyCode());
      assertEquals(amount, payment.amount());
  }

  @Test
  void whenStatusIsDeclinedThenPaymentIsCreated() {
    PaymentStatus status = PaymentStatus.DECLINED;
    int cardNumberLastFour = 1;
    int expiryMonth = Month.APRIL.getValue();
    int expiryYear = Year.now().plusYears(1).getValue();
    String currencyCode = "GBP";
    Currency currency = Currency.getInstance(currencyCode);
    int amount = 1000;

    Payment payment = Payment.create(status, cardNumberLastFour,
        expiryMonth, expiryYear, currency, amount);

    assertNotNull(payment);
    assertNotNull(payment.id());
    assertEquals(status, payment.status());
  }

  @Test
  void whenStatusIsNullThenThrowsNullPointerException() {
    PaymentStatus status = null;
    int cardNumberLastFour = 1;
    int expiryMonth = Month.APRIL.getValue();
    int expiryYear = Year.now().plusYears(1).getValue();
    String currencyCode = "GBP";
    Currency currency = Currency.getInstance(currencyCode);
    int amount = 1000;

    assertThrows(NullPointerException.class, () -> Payment.create(status, cardNumberLastFour,
        expiryMonth, expiryYear, currency, amount));
  }

  @Test
  void whenStatusIsRejectedThenThrowsIllegalArgumentException() {
    PaymentStatus status = PaymentStatus.REJECTED;
    int cardNumberLastFour = 1;
    int expiryMonth = Month.APRIL.getValue();
    int expiryYear = Year.now().plusYears(1).getValue();
    String currencyCode = "GBP";
    Currency currency = Currency.getInstance(currencyCode);
    int amount = 1000;

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> Payment.create(status, cardNumberLastFour,
            expiryMonth, expiryYear, currency, amount));

    assertEquals("PaymentStatus must be Authorised or Declined", exception.getMessage());
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 9999})
  void whenCardNumberLastFourIsValidThenPaymentIsCreated(int validCardNumberLastFour) {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int expiryMonth = Month.APRIL.getValue();
    int expiryYear = Year.now().plusYears(1).getValue();
    String currencyCode = "GBP";
    Currency currency = Currency.getInstance(currencyCode);
    int amount = 1000;

    Payment payment = Payment.create(status, validCardNumberLastFour,
        expiryMonth, expiryYear, currency, amount);
    assertNotNull(payment);
    assertNotNull(payment.id());
    assertEquals(validCardNumberLastFour, payment.cardNumberLastFour());
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 10000})
  void whenCardNumberLastFourIsInvalidThenThrowsIllegalArgumentException(int invalidCardNumberLastFour) {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int expiryMonth = Month.APRIL.getValue();
    int expiryYear = Year.now().plusYears(1).getValue();
    String currencyCode = "GBP";
    Currency currency = Currency.getInstance(currencyCode);
    int amount = 1000;

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> Payment.create(status, invalidCardNumberLastFour,
            expiryMonth, expiryYear, currency, amount));

    assertEquals("Card Number last 4 digits must be between 0 and 9999", exception.getMessage());
  }

  static Stream<Arguments> expiryMonthYearInFuture() {
      YearMonth now = YearMonth.now();
      YearMonth nextMonth = now.plusMonths(1);
      YearMonth nextYear = now.plusYears(1);
      return Stream.of(Arguments.arguments(now.getMonthValue(), now.getYear()),
          Arguments.arguments(nextMonth.getMonthValue(), nextMonth.getYear()),
          Arguments.arguments(nextYear.getMonthValue(), nextYear.getYear()),
          Arguments.arguments(11, 999999999));
  }

  @ParameterizedTest
  @MethodSource("expiryMonthYearInFuture")
  void whenExpiryMonthYearIsInFutureThenPaymentIsCreated(int expiryMonth, int expiryYear) {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1;
    String currencyCode = "GBP";
    Currency currency = Currency.getInstance(currencyCode);
    int amount = 1000;

    Payment payment = Payment.create(status, cardNumberLastFour,
        expiryMonth, expiryYear, currency, amount);

    assertNotNull(payment);
    assertNotNull(payment.id());
    assertEquals(expiryMonth, payment.expiryMonth());
    assertEquals(expiryYear, payment.expiryYear());
  }

  static Stream<Arguments> expiryMonthYearInPast() {
    YearMonth now = YearMonth.now();
    YearMonth lastMonth = now.minusMonths(1);
    YearMonth lastYear = now.minusYears(1);
    return Stream.of(Arguments.arguments(lastMonth.getMonthValue(), lastMonth.getYear()),
        Arguments.arguments(lastYear.getMonthValue(), lastYear.getYear()),
        Arguments.arguments(1, -1),
        Arguments.arguments(1,0),
        Arguments.arguments(1,1));
  }

  @ParameterizedTest
  @MethodSource("expiryMonthYearInPast")
  void whenExpiryMonthYearIsInPastThenThrowsIllegalArgumentException(int expiryMonth, int expiryYear) {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1;
    String currencyCode = "GBP";
    Currency currency = Currency.getInstance(currencyCode);
    int amount = 1000;

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> Payment.create(status, cardNumberLastFour,
            expiryMonth, expiryYear, currency, amount));

    assertEquals("Expiry Month+Year must be in the future", exception.getMessage());
  }

  @ParameterizedTest
  @CsvSource({"0, 0", "-1, 2026", "13, 2026", "1, -1000000000", "1, 1000000000"})
  void whenExpiryMonthYearIsInvalidThenThrowsIllegalArgumentException(int expiryMonth, int expiryYear) {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1;
    String currencyCode = "GBP";
    Currency currency = Currency.getInstance(currencyCode);
    int amount = 1000;

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> Payment.create(status, cardNumberLastFour,
            expiryMonth, expiryYear, currency, amount));

    assertTrue(exception.getMessage().startsWith("Invalid Month or Year"));
  }

  @Test
  void whenCurrencyIsInvalidThenThrowsIllegalArgumentException() {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1;
    int expiryMonth = Month.APRIL.getValue();
    int expiryYear = Year.now().plusYears(1).getValue();
    Currency currency = Currency.getInstance("INR");
    int amount = 1000;

    IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
        () -> Payment.create(status, cardNumberLastFour, expiryMonth, expiryYear, currency, amount));

    assertEquals("Currency must be one of GBP, USD or EUR", e.getMessage());
  }

  @Test
  void whenCurrencyIsNullThenThrowsNullPointerException() {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1;
    int expiryMonth = Month.APRIL.getValue();
    int expiryYear = Year.now().plusYears(1).getValue();
    Currency currency = null;
    int amount = 1000;

    assertThrows(NullPointerException.class, () -> Payment.create(status, cardNumberLastFour,
        expiryMonth, expiryYear, currency, amount));
  }

  @ParameterizedTest
  @ValueSource(ints = {1, Integer.MAX_VALUE})
  void whenAmountIsPositiveThenPaymentIsCreated(int amount) {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1;
    int expiryMonth = Month.APRIL.getValue();
    int expiryYear = Year.now().plusYears(1).getValue();
    String currencyCode = "GBP";
    Currency currency = Currency.getInstance(currencyCode);

   Payment payment = Payment.create(status, cardNumberLastFour,
            expiryMonth, expiryYear, currency, amount);

    assertNotNull(payment);
    assertNotNull(payment.id());
    assertEquals(amount, payment.amount());
  }

  @ParameterizedTest
  @ValueSource(ints = {0, -1, -1000})
  void whenAmountIsZeroOrNegativeThenThrowsIllegalArgumentException(int amount) {
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1;
    int expiryMonth = Month.APRIL.getValue();
    int expiryYear = Year.now().plusYears(1).getValue();
    String currencyCode = "GBP";
    Currency currency = Currency.getInstance(currencyCode);

    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> Payment.create(status, cardNumberLastFour,
            expiryMonth, expiryYear, currency, amount));

    assertEquals("Amount must be greater than 0", exception.getMessage());
  }
}
