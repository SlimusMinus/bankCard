package com.example.cardmanagement.service;

import com.example.cardmanagement.model.Card;
import com.example.cardmanagement.model.CardStatus;
import com.example.cardmanagement.model.User;
import com.example.cardmanagement.repository.CardRepository;
import com.example.cardmanagement.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CardServiceTest {
    @InjectMocks
    private CardService cardService;

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    private User testUser;
    private Card card1;
    private Card card2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("john");

        card1 = new Card();
        card1.setId(1L);
        card1.setUser(testUser);
        card1.setBalance(1000L);
        card1.setStatus(CardStatus.ACTIVE);

        card2 = new Card();
        card2.setId(2L);
        card2.setUser(testUser);
        card2.setBalance(500L);
        card2.setStatus(CardStatus.ACTIVE);
    }

    @Test
    void testCreateCard_Success() {
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(testUser));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Card created = cardService.createCard("123456", "John Doe", LocalDate.of(2026, 12, 31), "john");

        assertNotNull(created);
        assertEquals("John Doe", created.getOwner());
        assertEquals(CardStatus.ACTIVE, created.getStatus());
        assertEquals(0L, created.getBalance());
        assertEquals(testUser, created.getUser());
        assertNotNull(created.getCardNumberEncrypted());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void testGetUserCards_Success() {
        Page<Card> page = new PageImpl<>(List.of(card1, card2));
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(testUser));
        when(cardRepository.findByUser(eq(testUser), any(PageRequest.class))).thenReturn(page);

        Page<Card> result = cardService.getUserCards("john", 0, 10);

        assertEquals(2, result.getContent().size());
        verify(cardRepository, times(1)).findByUser(eq(testUser), any(PageRequest.class));
    }

    @Test
    void testBlockCard_Success() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card1));
        when(cardRepository.save(card1)).thenReturn(card1);

        cardService.blockCard(1L);

        assertEquals(CardStatus.BLOCKED, card1.getStatus());
        verify(cardRepository, times(1)).save(card1);
    }

    @Test
    void testActivateCard_Success() {
        card1.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card1));
        when(cardRepository.save(card1)).thenReturn(card1);

        cardService.activateCard(1L);

        assertEquals(CardStatus.ACTIVE, card1.getStatus());
        verify(cardRepository, times(1)).save(card1);
    }

    @Test
    void testDeleteCard_Success() {
        doNothing().when(cardRepository).deleteById(1L);

        cardService.deleteCard(1L);

        verify(cardRepository, times(1)).deleteById(1L);
    }

    @Test
    void testTransferBetweenOwnCards_Success() {
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card1));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(card2));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        cardService.transferBetweenOwnCards("john", 1L, 2L, 300L);

        assertEquals(700L, card1.getBalance());
        assertEquals(800L, card2.getBalance());
        verify(cardRepository, times(2)).save(any(Card.class));
    }

    @Test
    void testTransferBetweenOwnCards_InsufficientFunds() {
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card1));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(card2));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
            cardService.transferBetweenOwnCards("john", 1L, 2L, 2000L)
        );

        assertEquals("Insufficient funds", ex.getMessage());
    }
}
