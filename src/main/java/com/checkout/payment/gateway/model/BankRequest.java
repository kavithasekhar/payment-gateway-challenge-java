package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BankRequest(
    @JsonProperty("card_number") String cardNumber,
    @JsonProperty("expiry_date") String expiryDate,
    String currency,
    int amount,
    String cvv)
{
  @Override
  public String toString() {
    return "BankRequest{" +
        "cardNumber='" + getCardNumberLastFour(cardNumber) + '\'' +
        ", expiryDate='" + expiryDate + '\'' +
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