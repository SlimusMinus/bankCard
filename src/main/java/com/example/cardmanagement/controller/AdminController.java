package com.example.cardmanagement.controller;

import com.example.cardmanagement.model.*;
import com.example.cardmanagement.repository.UserRepository;
import com.example.cardmanagement.service.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired private CardService cardService;
    @Autowired private UserRepository userRepository;

    @PostMapping("/cards")
    public Card createCard(@RequestBody CreateCardRequest req) {
        return cardService.createCard(req.getCardNumber(), req.getOwner(), req.getExpiry(), req.getUsername());
    }

    @PostMapping("/users")
    public User createUser(@RequestBody CreateUserRequest req) {
        User u = new User();
        u.setUsername(req.getUsername());
        u.setPassword(req.getPassword()); // Admin should provide already hashed or use auth register endpoint
        u.setRole(req.getRole());
        return userRepository.save(u);
    }

    @DeleteMapping("/cards/{id}")
    public void deleteCard(@PathVariable Long id) { cardService.deleteCard(id); }

    @PostMapping("/cards/{id}/block")
    public void blockCard(@PathVariable Long id) { cardService.blockCard(id); }

    @PostMapping("/cards/{id}/activate")
    public void activateCard(@PathVariable Long id) { cardService.activateCard(id); }

    public static class CreateCardRequest {
        private String cardNumber;
        private String owner;
        private LocalDate expiry;
        private String username;
        public String getCardNumber(){return cardNumber;} public void setCardNumber(String s){cardNumber=s;}
        public String getOwner(){return owner;} public void setOwner(String s){owner=s;}
        public LocalDate getExpiry(){return expiry;} public void setExpiry(LocalDate d){ expiry=d;}
        public String getUsername(){return username;} public void setUsername(String s){username=s;}
    }
    public static class CreateUserRequest {
        private String username;
        private String password;
        private com.example.cardmanagement.model.Role role;
        public String getUsername(){return username;} public void setUsername(String s){username=s;}
        public String getPassword(){return password;} public void setPassword(String s){password=s;}
        public com.example.cardmanagement.model.Role getRole(){return role;} public void setRole(com.example.cardmanagement.model.Role r){role=r;}
    }
}
