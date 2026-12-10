package com.checkout.payment.gateway.mapper;

import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.Payment;
import org.springframework.stereotype.Component;
import java.util.Objects;

@Component
public class PaymentDtoMapper {

  public GetPaymentResponse toGetPaymentResponse(Payment payment) {
    Objects.requireNonNull(payment);
    return new GetPaymentResponse(payment.id(), payment.status(), payment.cardNumberLastFour(),
        payment.expiryMonth(),payment.expiryYear(),payment.currency().getCurrencyCode(),
        payment.amount());
  }
}
