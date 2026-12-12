package com.checkout.payment.gateway.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotNull.List;

public record PostPaymentRequest(
    String cardNumber,
    int expiryMonth,
    int expiryYear,
    String currency,
    int amount,
    String cvv
) {
  public String getExpiryDate() {
    return String.format("%02d/%d", expiryMonth, expiryYear);
  }

  public int getCardNumberLastFour() {
    String cardNumberLastFourStr = cardNumber.substring(cardNumber.length()-4);
    return Integer.parseInt(cardNumberLastFourStr);
  }

  @Override
  public String toString() {
    return "PostPaymentRequest{" +
        "cardNumber='" + getCardNumberLastFour(cardNumber) + '\'' +
        ", expiryMonth=" + expiryMonth +
        ", expiryYear=" + expiryYear +
        ", currency='" + currency + '\'' +
        ", amount=" + amount +
        ", cvv_exists='" + (cvv != null && !cvv.isBlank()) + '\'' +
        '}';
  }

  private String getCardNumberLastFour(String cardNumber) {
    if (cardNumber == null || cardNumber.length() < 4) {
      return cardNumber;
    }
    return cardNumber.substring(cardNumber.length() - 4);
  }
}
