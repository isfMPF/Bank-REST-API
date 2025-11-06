package com.example.bankcards.service;

import com.example.bankcards.dto.requestDto.CardRequestDTO;
import com.example.bankcards.dto.responseDto.CardResponseDTO;
import com.example.bankcards.entity.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICardService {

    Card createCard(CardRequestDTO cardRequestDTO);

    void activeCard(String cardNumber);

    void blockCard(String cardNumber);

    void deleteCardByNumber(String cardNumber);

    Page<CardResponseDTO> getAllCards(Pageable pageable);

    Page<CardResponseDTO> getCardsByOwnerId(Long id, Pageable pageable);

    Card findCardByNumber(String cardNumber);

}
