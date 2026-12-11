package com.checkout.payment.gateway.model;

public record BankResponse(boolean authorized, String authorizationCode) {}
