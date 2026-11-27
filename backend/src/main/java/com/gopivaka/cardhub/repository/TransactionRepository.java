package com.gopivaka.cardhub.repository;

import com.gopivaka.cardhub.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCardIdOrderByTransactionDateDesc(Long cardId);

    List<Transaction> findByCardIdAndTransactionDateBetween(Long cardId, LocalDateTime from, LocalDateTime to);
}
