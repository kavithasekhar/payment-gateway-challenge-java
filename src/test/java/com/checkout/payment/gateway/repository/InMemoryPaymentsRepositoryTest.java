package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.Payment;
import org.junit.jupiter.api.Test;
import java.time.YearMonth;
import java.util.Currency;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryPaymentsRepositoryTest {

  private static final Payment DEFAULT_PAYMENT = Payment.create(PaymentStatus.AUTHORIZED,1000,
      YearMonth.now().getMonthValue(), YearMonth.now().getYear(), Currency.getInstance("GBP"), 1000);

  @Test
  void whenPaymentIdNotExistsInRepoThenPaymentIsStoredAndRetrieved() {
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
  void whenPaymentIdAlreadyExistsInRepoThenOriginalPaymentIsRetrieved() {
    PaymentsRepository repo = new InMemoryPaymentsRepository();
    repo.add(DEFAULT_PAYMENT);

    Payment newPaymentWithSameId = new Payment(DEFAULT_PAYMENT.id(), DEFAULT_PAYMENT.status(),
        DEFAULT_PAYMENT.cardNumberLastFour(), DEFAULT_PAYMENT.expiryMonth(),
        DEFAULT_PAYMENT.expiryYear(), DEFAULT_PAYMENT.currency(), 2000);
    repo.add(newPaymentWithSameId);

    Optional<Payment> actualOptionalPayment = repo.get(DEFAULT_PAYMENT.id());

    assertTrue(actualOptionalPayment.isPresent());
    Payment actualPayment = actualOptionalPayment.get();
    assertNotNull(actualPayment);
    assertEquals(DEFAULT_PAYMENT.id(), actualPayment.id());
    assertEquals(DEFAULT_PAYMENT.status(), actualPayment.status());
    assertEquals(DEFAULT_PAYMENT.amount(), actualPayment.amount());
  }

  @Test
  void whenPaymentIdNotExistsDuringGetThenEmptyIsReturned() {
    PaymentsRepository repo = new InMemoryPaymentsRepository();
    Optional<Payment> actualOptionalPayment = repo.get(DEFAULT_PAYMENT.id());

    assertTrue(actualOptionalPayment.isEmpty());
  }

  @Test
  void whenPaymentIdIsNullDuringGetThenNullPointerExceptionIsThrown() {
    PaymentsRepository repo = new InMemoryPaymentsRepository();
    Exception e = assertThrows(NullPointerException.class, () -> repo.get(null));
    assertEquals("id must not be null", e.getMessage());
  }

  @Test
  void whenPaymentIsNullDuringAddThenNullPointerExceptionIsThrown() {
    PaymentsRepository repo = new InMemoryPaymentsRepository();

    Exception e = assertThrows(NullPointerException.class, () -> repo.add(null));
    assertEquals("payment must not be null", e.getMessage());
  }

}
