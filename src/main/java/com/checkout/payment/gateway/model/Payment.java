package com.checkout.payment.gateway.model;

import com.checkout.payment.gateway.enums.PaymentStatus;
import java.time.Year;
import java.time.YearMonth;
import java.util.Objects;
import java.util.UUID;
import java.util.Currency;

public record Payment(UUID id, PaymentStatus status, int cardNumberLastFour,
                      int expiryMonth, int expiryYear, Currency currency, int amount) {

    public Payment {
      Objects.requireNonNull(id);
      Objects.requireNonNull(status);
      Objects.requireNonNull(currency);

      if (!(status == PaymentStatus.AUTHORIZED || status == PaymentStatus.DECLINED)) {
        throw new IllegalArgumentException("PaymentStatus must be Authorised or Declined");
      }

      if(cardNumberLastFour < 0 || cardNumberLastFour > 9999) {
        throw new IllegalArgumentException("Card Number last 4 digits must be between 0 and 9999");
      }

      if(expiryMonth < 1 || expiryMonth > 12) {
        throw new IllegalArgumentException("Expiry Month must be between 1 and 12");
      }

      if(expiryYear <= 0 || expiryYear > Year.MAX_VALUE) {
        throw new IllegalArgumentException("Expiry Year must be between 1 and 999,999,999");
      }

      if(YearMonth.now().isAfter(YearMonth.of(expiryYear, expiryMonth))) {
        throw new IllegalArgumentException("Expiry Month+Year must be in the future");
      }

      if(amount <= 0) {
        throw new IllegalArgumentException("Amount must be greater than 0");
      }
    }

    public static Payment create(PaymentStatus status, int cardNumberLastFour,
        int expiryMonth, int expiryYear, Currency currency, int amount) {
        return new Payment(UUID.randomUUID(), status, cardNumberLastFour, expiryMonth, expiryYear, currency, amount);
    }
}