package com.example.gymsaas.billing.repository;

import com.example.gymsaas.billing.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    Optional<Payment> findByReference(String reference);

    List<Payment> findBySubscriptionId(UUID subscriptionId);

    List<Payment> findBySubscriptionMemberId(UUID memberId);
}