package com.checkout.payment.gateway.model;

public record BankRequest(String cardNumber,
                          String expiryDate,
                          String currency,
                          int amount,
                          int cvv) {}