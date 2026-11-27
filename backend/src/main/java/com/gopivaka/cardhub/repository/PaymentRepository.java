package com.gopivaka.cardhub.repository;

import com.gopivaka.cardhub.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByCardIdOrderByPaymentDateDesc(Long cardId);
}
