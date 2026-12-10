package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.model.Payment;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryPaymentsRepository implements PaymentsRepository {
  private final HashMap<UUID, Payment> payments = new HashMap<>();

  public void add(Payment payment) {
    Objects.requireNonNull(payment, "payment must not be null");
    payments.putIfAbsent(payment.id(), payment);
  }

  public Optional<Payment> get(UUID id) {
    Objects.requireNonNull(id, "id must not be null");
    return Optional.ofNullable(payments.get(id));
  }

}
