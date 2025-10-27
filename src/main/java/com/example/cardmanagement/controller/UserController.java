package com.example.cardmanagement.controller;

import com.example.cardmanagement.model.Card;
import com.example.cardmanagement.service.CardService;
import com.example.cardmanagement.util.CardUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
public class UserController {
    @Autowired private CardService cardService;

    @GetMapping("/cards")
    public Page<CardView> myCards(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  Authentication auth) {
        String username = auth.getName();
        Page<Card> p = cardService.getUserCards(username, page, size);
        return new PageImpl<>(p.getContent().stream().map(c -> {
            CardView v = new CardView();
            v.setId(c.getId());
            v.setOwner(c.getOwner());
            v.setExpiry(c.getExpiry());
            v.setStatus(c.getStatus());
            v.setBalance(c.getBalance());
            v.setMaskedNumber(CardUtils.mask(CardUtils.decrypt(c.getCardNumberEncrypted())));
            return v;
        }).collect(Collectors.toList()), p.getPageable(), p.getTotalElements());
    }

    @PostMapping("/cards/{id}/request-block")
    public void requestBlock(@PathVariable Long id, Authentication auth) {
        cardService.blockCard(id);
    }

    @PostMapping("/cards/transfer")
    public void transfer(@RequestBody TransferRequest req, Authentication auth) {
        cardService.transferBetweenOwnCards(auth.getName(), req.getFromCardId(), req.getToCardId(), req.getAmount());
    }

    public static class CardView {
        private Long id;
        private String maskedNumber;
        private String owner;
        private java.time.LocalDate expiry;
        private com.example.cardmanagement.model.CardStatus status;
        private Long balance;
        // getters/setters
        public Long getId(){return id;} public void setId(Long v){id=v;}
        public String getMaskedNumber(){return maskedNumber;} public void setMaskedNumber(String s){maskedNumber=s;}
        public String getOwner(){return owner;} public void setOwner(String s){owner=s;}
        public java.time.LocalDate getExpiry(){return expiry;} public void setExpiry(java.time.LocalDate d){expiry=d;}
        public com.example.cardmanagement.model.CardStatus getStatus(){return status;} public void setStatus(com.example.cardmanagement.model.CardStatus s){status=s;}
        public Long getBalance(){return balance;} public void setBalance(Long b){balance=b;}
    }

    public static class TransferRequest {
        private Long fromCardId;
        private Long toCardId;
        private Long amount;
        public Long getFromCardId(){return fromCardId;} public void setFromCardId(Long v){fromCardId=v;}
        public Long getToCardId(){return toCardId;} public void setToCardId(Long v){toCardId=v;}
        public Long getAmount(){return amount;} public void setAmount(Long v){amount=v;}
    }
}
