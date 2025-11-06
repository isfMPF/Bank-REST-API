package com.example.bankcards.service.impl;

import com.example.bankcards.dto.requestDto.CardRequestDTO;
import com.example.bankcards.dto.responseDto.CardResponseDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.ICardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CardServiceImpl implements ICardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardMapper cardMapper;

    public CardServiceImpl(CardRepository cardRepository, UserRepository userRepository, CardMapper cardMapper) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.cardMapper = cardMapper;
    }

    @Transactional
    public Card createCard(CardRequestDTO cardRequestDTO){

        User owner = userRepository.findById(cardRequestDTO.getOwnerId())
                .orElseThrow(() -> new UserNotFoundException(
                        String.format("Пользователь с ID = %d не найден", cardRequestDTO.getOwnerId())
                ));
        Card card = cardMapper.toEntity(cardRequestDTO);
        card.setOwner(owner);
        card.setStatus(CardStatus.ACTIVE);
        return cardRepository.save(card);
    }

    @Transactional
    public void activeCard(String cardNumber){

        Card card = cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена"));

        card.setStatus(CardStatus.ACTIVE);
    }

    @Transactional
    public void blockCard(String cardNumber){

        Card card = cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена"));

        card.setStatus(CardStatus.BLOCKED);
    }

    @Transactional
    public void deleteCardByNumber(String cardNumber){

        Card card = cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена"));

        card.setStatus(CardStatus.DELETED);

    }

    @Transactional(readOnly = true)
    public Page<CardResponseDTO> getAllCards(Pageable pageable){
        return cardRepository.findAll(pageable)
                .map(cardMapper::toCardResponseDTO);

    }

    @Transactional(readOnly = true)
    public Page<CardResponseDTO> getCardsByOwnerId(Long id, Pageable pageable){

        if(!userRepository.existsById(id)){
            throw new UserNotFoundException("Пользователь с id " + id + " не найден");
        }

        return cardRepository.findByOwnerId(id, pageable)
                .map(cardMapper::toCardResponseDTO);
    }

    @Transactional(readOnly = true)
    public Card findCardByNumber(String cardNumber){
        return cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new CardNotFoundException(
                        String.format("Карта с номером %s не найдена", cardNumber)));
    }




}
