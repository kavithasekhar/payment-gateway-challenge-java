package com.checkout.payment.gateway.validation;

import com.checkout.payment.gateway.exception.InvalidPaymentRequestException;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentRequestValidatorTest {

  private final Clock clock = Clock.fixed(Instant.parse("2026-12-12T12:00:00Z"), ZoneOffset.UTC);
  private final PaymentRequestValidator validator = new PaymentRequestValidator(clock);

  @Test
  void whenPaymentRequestIsValidThenValidationExceptionIsNotThrown() {
    PostPaymentRequest paymentRequest = new PostPaymentRequest("123456789012345", 12,
        2027, "GBP", 1000, "123");

    assertDoesNotThrow(() -> validator.validate(paymentRequest));
  }

  @Test
  void whenPaymentRequestIsNullThenValidationExceptionIsThrown() {
    InvalidPaymentRequestException e =
        assertThrows(InvalidPaymentRequestException.class,
            () -> validator.validate(null));

    assertEquals("Payment request must not be null", e.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = {"1234567890123456789", "123456789012345678", "12345678901234567",
      "1234567890123456", "123456789012345", "12345678901234"})
  void whenCardNumberIsValidThenValidationExceptionIsNotThrown(String cardNumber) {
    PostPaymentRequest paymentRequest = new PostPaymentRequest(cardNumber, 12,
        2027, "GBP", 1000, "123");

    assertDoesNotThrow(() -> validator.validate(paymentRequest));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "abc", "0", "123",
                                "1234567890123", "12345678901234567890", "1234567890123 ",
                                "  45678901234567890"})
  void whenCardNumberIsInvalidThenValidationExceptionIsThrown(String cardNumber) {
    PostPaymentRequest paymentRequest = new PostPaymentRequest(cardNumber, 12,
        2027, "GBP", 1000, "123");

    InvalidPaymentRequestException e =
        assertThrows(InvalidPaymentRequestException.class,
            () -> validator.validate(paymentRequest));

    assertEquals("CardNumber must be between 14 and 19 digits long", e.getMessage());
  }

  @ParameterizedTest
  @CsvSource({"12, 2026", "1, 2027", "6, 999999999"})
  void whenMonthYearIsInFutureThenValidationExceptionIsNotThrown(int expiryMonth, int expiryYear) {
    PostPaymentRequest paymentRequest = new PostPaymentRequest("123456789012345", expiryMonth,
        expiryYear, "GBP", 1000, "123");

    assertDoesNotThrow(() -> validator.validate(paymentRequest));
  }

  @ParameterizedTest
  @CsvSource({"0, 0", "-1, 2026", "13, 2026", "1, -1000000000", "1, 1000000000"})
  void whenMonthYearIsInvalidThenValidationExceptionIsThrown(int expiryMonth, int expiryYear) {
    PostPaymentRequest paymentRequest = new PostPaymentRequest("123456789012345", expiryMonth,
        expiryYear, "GBP", 1000, "123");

    InvalidPaymentRequestException e =
        assertThrows(InvalidPaymentRequestException.class,
            () -> validator.validate(paymentRequest));

    assertTrue(e.getMessage().startsWith("Invalid Month or Year"));
  }

  @ParameterizedTest
  @CsvSource({"11, 2026", "1, -1"})
  void whenMonthYearIsInPastThenValidationExceptionIsThrown(int expiryMonth, int expiryYear) {
    PostPaymentRequest paymentRequest = new PostPaymentRequest("123456789012345", expiryMonth,
        expiryYear, "GBP", 1000, "123");

    InvalidPaymentRequestException e =
        assertThrows(InvalidPaymentRequestException.class,
            () -> validator.validate(paymentRequest));

    assertEquals("Expiry Month+Year must be in the future", e.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = {"GBP", "USD", "EUR"})
  void whenCurrencyIsValidThenValidationExceptionIsNotThrown(String currency) {
    PostPaymentRequest paymentRequest = new PostPaymentRequest("123456789012345", 12,
        2027, currency, 1000, "123");

    assertDoesNotThrow(() -> validator.validate(paymentRequest));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "0", "gbp", "abc", "INR", "GBP&", "GBP  ", "  GBP"})
  void whenCurrencyIsInvalidThenValidationExceptionIsThrown(String currency) {
    PostPaymentRequest paymentRequest = new PostPaymentRequest("123456789012345", 12,
        2027, currency, 1000, "123");

    InvalidPaymentRequestException e =
        assertThrows(InvalidPaymentRequestException.class,
            () -> validator.validate(paymentRequest));

    assertEquals("Currency must be one of GBP, USD or EUR", e.getMessage());
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 100, 1000, Integer.MAX_VALUE})
  void whenAmountIsValidThenValidationExceptionIsNotThrown(int amount) {
    PostPaymentRequest paymentRequest = new PostPaymentRequest("123456789012345", 12,
        2027, "GBP", amount, "123");

    assertDoesNotThrow(() -> validator.validate(paymentRequest));
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 0})
  void whenAmountIsInvalidThenValidationExceptionIsThrown(int amount) {
    PostPaymentRequest paymentRequest = new PostPaymentRequest("123456789012345", 12,
        2027, "GBP", amount, "123");

    InvalidPaymentRequestException e =
        assertThrows(InvalidPaymentRequestException.class,
            () -> validator.validate(paymentRequest));

    assertEquals("Amount must be greater than 0", e.getMessage());
  }

  @ParameterizedTest
  @ValueSource(strings = {"123", "1234", "0123", "1230", "120", "012"})
  void whenCvvIsValidThenValidationExceptionIsNotThrown(String cvv) {
    PostPaymentRequest paymentRequest = new PostPaymentRequest("123456789012345", 12,
        2027, "GBP", 1000, cvv);

    assertDoesNotThrow(() -> validator.validate(paymentRequest));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "abc", "1", "12", "12345", "-1", "0", "123 ", "  123"})
  void whenCvvIsInvalidThenValidationExceptionIsThrown(String cvv) {
    PostPaymentRequest paymentRequest = new PostPaymentRequest("123456789012345", 12,
        2027, "GBP", 1000, cvv);

    InvalidPaymentRequestException e =
        assertThrows(InvalidPaymentRequestException.class,
            () -> validator.validate(paymentRequest));

    assertEquals("cvv must be 3 or 4 digits long", e.getMessage());
  }
}
