package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.model.Payment;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import java.util.HashMap;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryPaymentsRepository implements PaymentsRepository {
  private final HashMap<UUID, Payment> payments = new HashMap<>();

  public void add(Payment payment) {
    payments.put(payment.id(), payment);
  }

  public Optional<Payment> get(UUID id) {
    return Optional.ofNullable(payments.get(id));
  }

}
