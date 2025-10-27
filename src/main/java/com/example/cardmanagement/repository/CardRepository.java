package com.example.cardmanagement.repository;

import com.example.cardmanagement.model.Card;
import com.example.cardmanagement.model.CardStatus;
import com.example.cardmanagement.model.User;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {
    Page<Card> findByUser(User user, Pageable pageable);
}
