package com.example.cardmanagement.service;

import com.example.cardmanagement.model.*;
import com.example.cardmanagement.repository.*;
import com.example.cardmanagement.util.CardUtils;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@AllArgsConstructor
public class CardService {
    @Autowired private CardRepository cardRepository;
    @Autowired private UserRepository userRepository;

    public Card createCard(String plainNumber, String owner, LocalDate expiry, String username) {
        User u = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        Card c = new Card();
        c.setCardNumberEncrypted(CardUtils.encrypt(plainNumber));
        c.setOwner(owner);
        c.setExpiry(expiry);
        c.setStatus(CardStatus.ACTIVE);
        c.setBalance(0L);
        c.setUser(u);
        return cardRepository.save(c);
    }

    public Page<Card> getUserCards(String username, int page, int size) {
        User u = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        Page<Card> p = cardRepository.findByUser(u, PageRequest.of(page, size));
        return p;
    }

    public Optional<Card> getCard(Long id) { return cardRepository.findById(id); }

    @Transactional
    public void blockCard(Long id) {
        Card c = cardRepository.findById(id).orElseThrow(() -> new RuntimeException("Card not found"));
        c.setStatus(CardStatus.BLOCKED);
        cardRepository.save(c);
    }

    @Transactional
    public void activateCard(Long id) {
        Card c = cardRepository.findById(id).orElseThrow(() -> new RuntimeException("Card not found"));
        c.setStatus(CardStatus.ACTIVE);
        cardRepository.save(c);
    }

    @Transactional
    public void deleteCard(Long id) { cardRepository.deleteById(id); }

    @Transactional
    public void transferBetweenOwnCards(String username, Long fromId, Long toId, long amount) {
        if (amount <= 0) throw new RuntimeException("Amount must be positive");
        User u = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        Card from = cardRepository.findById(fromId).orElseThrow(() -> new RuntimeException("From card not found"));
        Card to = cardRepository.findById(toId).orElseThrow(() -> new RuntimeException("To card not found"));
        if (!from.getUser().getId().equals(u.getId()) || !to.getUser().getId().equals(u.getId())) {
            throw new RuntimeException("Cards do not belong to user");
        }
        if (from.getBalance() < amount) throw new RuntimeException("Insufficient funds");
        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);
        cardRepository.save(from);
        cardRepository.save(to);
    }
}
