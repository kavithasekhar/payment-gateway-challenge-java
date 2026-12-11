package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PostPaymentRequest(
    @JsonProperty("card_number") String cardNumber,
    @JsonProperty("expiry_month") int expiryMonth,
    @JsonProperty("expiry_year") int expiryYear,
    String currency,
    int amount,
    int cvv
) {

  @JsonProperty("expiry_date")
  public String getExpiryDate() {
    return String.format("%02d/%d", expiryMonth, expiryYear);
  }

  public int getCardNumberLastFour() {
    String cardNumberLastFourStr = cardNumber.substring(cardNumber.length()-4);
    return Integer.parseInt(cardNumberLastFourStr);
  }

}
