package com.checkout.payment.gateway.model;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PostPaymentRequestTest {

  @ParameterizedTest
  @CsvSource({"12, 2026, 12/2026", "01, 2027, 01/2027"})
  void whenExpiryMonthAndYearGivenThenFormattedExpiryDateIsReturned(int expiryMonth, int expiryYear,
      String expectedExpiryDate) {
    String cardNumber = "1234567890123434";
    String currencyCode = "GBP";
    int amount = 1000;
    String cvv = "1234";

    PostPaymentRequest request = new PostPaymentRequest(cardNumber, expiryMonth, expiryYear,
        currencyCode, amount, cvv);

    String actualExpiryDate = request.getExpiryDate();

    assertEquals(expectedExpiryDate, actualExpiryDate);
  }

  @ParameterizedTest
  @CsvSource({"1234567890160001, 0001", "1234556778889971, 9971"})
  void whenFullCardNumberIsGivenThenOnlyLastFourDigitsAreReturned(String cardNumber,
      int expectedCardNumberLastFour) {
    String currencyCode = "GBP";
    int expiryMonth = 12;
    int expiryYear = 2027;
    int amount = 1000;
    String cvv = "1234";

    PostPaymentRequest request = new PostPaymentRequest(cardNumber, expiryMonth, expiryYear,
        currencyCode, amount, cvv);

    int actualCardNumberLastFour = request.getCardNumberLastFour();

    assertEquals(expectedCardNumberLastFour, actualCardNumberLastFour);
  }

}