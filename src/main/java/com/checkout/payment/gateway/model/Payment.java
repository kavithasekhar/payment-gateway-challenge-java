package com.checkout.payment.gateway.model;

import com.checkout.payment.gateway.enums.PaymentStatus;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.YearMonth;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.Currency;

public record Payment(UUID id, PaymentStatus status, int cardNumberLastFour,
                      int expiryMonth, int expiryYear, Currency currency, int amount) {

    public static final Set<Currency> SUPPORTED_CURRENCIES = Set.of(
      Currency.getInstance("GBP"),
      Currency.getInstance("USD"),
      Currency.getInstance("EUR")
    );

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

      try {
        YearMonth givenYearMonth = YearMonth.of(expiryYear, expiryMonth);
        if(givenYearMonth.isBefore(YearMonth.now(Clock.systemUTC()))) {
          throw new IllegalArgumentException("Expiry Month+Year must be in the future");
        }
      } catch(DateTimeException e) {
        throw new IllegalArgumentException("Invalid Month or Year: " + e.getMessage());
      }

      if(!SUPPORTED_CURRENCIES.contains(currency)) {
        throw new IllegalArgumentException("Currency must be one of GBP, USD or EUR");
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