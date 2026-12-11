package com.checkout.payment.gateway.mapper;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.BankRequest;
import com.checkout.payment.gateway.model.BankResponse;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.Payment;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import org.springframework.stereotype.Component;
import java.util.Currency;
import java.util.Objects;

@Component
public class PaymentDtoMapper {

  public GetPaymentResponse toGetPaymentResponse(Payment payment) {
    Objects.requireNonNull(payment);
    return new GetPaymentResponse(payment.id(), payment.status(), payment.cardNumberLastFour(),
        payment.expiryMonth(),payment.expiryYear(),payment.currency().getCurrencyCode(),
        payment.amount());
  }

  public BankRequest fromPostPaymentRequest(PostPaymentRequest paymentRequest) {
    Objects.requireNonNull(paymentRequest);
    return new BankRequest(paymentRequest.cardNumber(), paymentRequest.getExpiryDate(),
        paymentRequest.currency(), paymentRequest.amount(), paymentRequest.cvv());
  }

  public Payment toPayment(PostPaymentRequest paymentRequest, BankResponse bankResponse) {
    Objects.requireNonNull(paymentRequest);
    PaymentStatus status = bankResponse.authorized()? PaymentStatus.AUTHORIZED: PaymentStatus.DECLINED;

    return Payment.create(status, paymentRequest.getCardNumberLastFour(), paymentRequest.expiryMonth(),
        paymentRequest.expiryYear(), Currency.getInstance(paymentRequest.currency()), paymentRequest.amount());
  }

  public PostPaymentResponse toPostPaymentResponse(Payment payment) {
    Objects.requireNonNull(payment);
    return new PostPaymentResponse(payment.id(), payment.status(), payment.cardNumberLastFour(),
        payment.expiryMonth(),payment.expiryYear(),payment.currency().getCurrencyCode(),
        payment.amount());
  }

}
