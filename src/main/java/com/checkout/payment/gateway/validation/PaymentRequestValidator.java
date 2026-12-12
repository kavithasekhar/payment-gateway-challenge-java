package com.checkout.payment.gateway.validation;

import com.checkout.payment.gateway.exception.InvalidPaymentRequestException;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.YearMonth;
import java.util.Set;

@Component
public class PaymentRequestValidator {

  private final Clock clock;

  @Autowired
  public PaymentRequestValidator() {
    this(Clock.systemUTC());
  }

  public PaymentRequestValidator(Clock clock) {
    this.clock = clock;
  }

  private static final Set<String> SUPPORTED_CURRENCIES = Set.of("GBP", "USD", "EUR");

  public void validate(PostPaymentRequest paymentRequest) {
    if(paymentRequest == null) {
      throw new InvalidPaymentRequestException("Payment request must not be null");
    }
    validateCardNumber(paymentRequest.cardNumber());
    validateExpiryDate(paymentRequest.expiryMonth(), paymentRequest.expiryYear());
    validateCurrency(paymentRequest.currency());
    validateAmount(paymentRequest.amount());
    validateCvv(paymentRequest.cvv());
  }

  private void validateCvv(String cvv) {
    if(cvv == null || !cvv.matches("^\\d{3,4}$")) {
      throw new InvalidPaymentRequestException("cvv must be 3 or 4 digits long");
    }
  }

  private void validateAmount(int amount) {
    if(amount <= 0) {
      throw new InvalidPaymentRequestException("Amount must be greater than 0");
    }
  }

  private void validateCurrency(String currency) {
    if(currency == null || !SUPPORTED_CURRENCIES.contains(currency)) {
      throw new InvalidPaymentRequestException("Currency must be one of GBP, USD or EUR");
    }
  }

  private void validateExpiryDate(int expiryMonth, int expiryYear) {
    try {
      YearMonth givenYearMonth = YearMonth.of(expiryYear, expiryMonth);
      if(givenYearMonth.isBefore(YearMonth.now(clock))) {
        throw new InvalidPaymentRequestException("Expiry Month+Year must be in the future");
      }
    } catch(DateTimeException e) {
        throw new InvalidPaymentRequestException("Invalid Month or Year: " + e.getMessage());
    }
  }

  private void validateCardNumber(String cardNumber) {
    if(cardNumber == null || !cardNumber.matches("^\\d{14,19}$")) {
      throw new InvalidPaymentRequestException("CardNumber must be between 14 and 19 digits long");
    }
  }

}
