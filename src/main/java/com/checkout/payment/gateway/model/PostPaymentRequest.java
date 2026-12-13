package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

public record PostPaymentRequest(
    @JsonProperty("card_number") String cardNumber,
    @JsonProperty("expiry_month") int expiryMonth,
    @JsonProperty("expiry_year") int expiryYear,
    String currency,
    int amount,
    String cvv
) {
  @JsonIgnore
  public String getExpiryDate() {
    return String.format("%02d/%d", expiryMonth, expiryYear);
  }

  @JsonIgnore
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
