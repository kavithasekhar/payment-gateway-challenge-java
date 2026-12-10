package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.Payment;
import org.junit.jupiter.api.Test;
import java.time.YearMonth;
import java.util.Currency;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryPaymentsRepositoryTest {

  private static final Payment DEFAULT_PAYMENT = Payment.create(PaymentStatus.AUTHORIZED,1000,
      YearMonth.now().getMonthValue(), YearMonth.now().getYear(), Currency.getInstance("GBP"), 1000);

  @Test
  void whenPaymentWithIdExistsThenCorrectPaymentIsRetrieved() {
      PaymentsRepository repo = new InMemoryPaymentsRepository();
      repo.add(DEFAULT_PAYMENT);
      Optional<Payment> actualOptionalPayment = repo.get(DEFAULT_PAYMENT.id());

      assertTrue(actualOptionalPayment.isPresent());
      Payment actualPayment = actualOptionalPayment.get();
      assertNotNull(actualPayment);
      assertEquals(DEFAULT_PAYMENT.id(), actualPayment.id());
      assertEquals(DEFAULT_PAYMENT.status(), actualPayment.status());
      assertEquals(DEFAULT_PAYMENT.cardNumberLastFour(), actualPayment.cardNumberLastFour());
      assertEquals(DEFAULT_PAYMENT.expiryMonth(), actualPayment.expiryMonth());
      assertEquals(DEFAULT_PAYMENT.expiryYear(), actualPayment.expiryYear());
      assertEquals(DEFAULT_PAYMENT.currency(), actualPayment.currency());
      assertEquals(DEFAULT_PAYMENT.amount(), actualPayment.amount());
  }

  @Test
  void whenPaymentWithIdNotExistsThenEmptyIsReturned() {
    PaymentsRepository repo = new InMemoryPaymentsRepository();
    Optional<Payment> actualOptionalPayment = repo.get(DEFAULT_PAYMENT.id());

    assertTrue(actualOptionalPayment.isEmpty());
  }

}
