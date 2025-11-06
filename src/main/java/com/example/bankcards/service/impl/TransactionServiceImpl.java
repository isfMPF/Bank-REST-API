package com.example.bankcards.service.impl;

import com.example.bankcards.dto.requestDto.TransactionRequestDTO;
import com.example.bankcards.dto.responseDto.TransactionResponseDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.TransactionFailedException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.mapper.TransactionMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.ITransactionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionServiceImpl implements ITransactionService {


    private final UserRepository userRepository;
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;

    public TransactionServiceImpl(UserRepository userRepository, CardRepository cardRepository, TransactionRepository transactionRepository, TransactionMapper transactionMapper) {
        this.userRepository = userRepository;
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
        this.transactionMapper = transactionMapper;
    }

    @Transactional
    public TransactionResponseDTO transfer (TransactionRequestDTO transactionRequestDTO, Long userId){

        String senderCardNumber = transactionRequestDTO.getSenderCard();
        String receiverCardNumber = transactionRequestDTO.getReceiverCard();
        BigDecimal amount = transactionRequestDTO.getAmount();

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма перевода должна быть больше нуля");
        }

        List<Card> userCards = getCardsUser(userId);
        if(userCards.isEmpty()){
            throw new CardNotFoundException("У пользователя нет карт");
        }

        Card senderCard = userCards.stream()
                .filter(card -> card.getCardNumber().equals(senderCardNumber))
                .findFirst()
                .orElseThrow(() -> new CardNotFoundException(
                        String.format("Карта-отправитель %s не найдена у пользователя", senderCardNumber)));

        Card receiverCard = userCards.stream()
                .filter(card -> card.getCardNumber().equals(receiverCardNumber))
                .findFirst()
                .orElseThrow(() -> new CardNotFoundException(
                        String.format("Карта-получатель %s не найдена у пользователя", receiverCardNumber)));

        if(senderCard.getStatus() == CardStatus.BLOCKED || senderCard.getStatus() == CardStatus.EXPIRED ||
                senderCard.getStatus() == CardStatus.DELETED || receiverCard.getStatus() == CardStatus.DELETED ||
                receiverCard.getStatus() == CardStatus.BLOCKED || receiverCard.getStatus() == CardStatus.EXPIRED ){
            throw new TransactionFailedException("Карта заблокировано или срок истёк");
        }

        if(senderCard.getBalance().compareTo(amount) < 0){
            throw new IllegalArgumentException("Недостаточно средств на карте отправителя");
        }

        senderCard.setBalance(senderCard.getBalance().subtract(amount));
        receiverCard.setBalance(receiverCard.getBalance().add(amount));

        cardRepository.save(senderCard);
        cardRepository.save(receiverCard);

        Transaction transaction = transactionMapper.toTransactionEntity(transactionRequestDTO);

        transactionRepository.save(transaction);

        return transactionMapper.toTransactionResponseDTO(transaction);
    }

    @Transactional(readOnly = true)
    private List<Card> getCardsUser(Long userId){

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Идентификатор пользователя должен быть положительным числом");
        }

        if(!userRepository.existsById(userId)){
            throw new UserNotFoundException("Пользователь с id " + userId + " не найден");
        }
        List<Card> cards = cardRepository.findAllByOwnerId(userId);
        if(cards.isEmpty()){
            throw new CardNotFoundException("У пользователя нет карт");
        }

        return cards;
    }
}
