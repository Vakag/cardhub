package com.gopivaka.cardhub.repository;

import com.gopivaka.cardhub.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {
}
