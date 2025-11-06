package com.example.bankcards.mapper;

import com.example.bankcards.dto.requestDto.TransactionRequestDTO;
import com.example.bankcards.dto.responseDto.TransactionResponseDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.enums.TransactionStatus;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.util.MaskCardsNumber;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TransactionMapper {

    private final CardRepository cardRepository;

    public TransactionMapper(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    public TransactionResponseDTO toTransactionResponseDTO(Transaction transaction){

        TransactionResponseDTO dto = new TransactionResponseDTO();
        dto.setSenderCard(MaskCardsNumber.MaskCardNumber(transaction.getSenderCard().getCardNumber()));
        dto.setReceiverCard(MaskCardsNumber.MaskCardNumber(transaction.getReceiverCard().getCardNumber()));
        dto.setAmount(transaction.getAmount());
        dto.setTransactionDate(transaction.getTransactionDate());
        dto.setStatus(transaction.getStatus().name());
        dto.setDescription(transaction.getDescription());
        return dto;
    }

    public Transaction toTransactionEntity(TransactionRequestDTO transactionRequestDTO){

        Card senderCard = cardRepository.findByCardNumber(transactionRequestDTO.getSenderCard())
                .orElseThrow(() -> new CardNotFoundException(
                        String.format("Карта-отправитель с номером %s не найдена", transactionRequestDTO.getSenderCard())));

        Card receiverCard = cardRepository.findByCardNumber(transactionRequestDTO.getReceiverCard())
                .orElseThrow(() -> new CardNotFoundException(
                        String.format("Карта-получатель с номером %s не найдена", transactionRequestDTO.getReceiverCard())));

        Transaction transaction = new Transaction();
        transaction.setSenderCard(senderCard);
        transaction.setReceiverCard(receiverCard);
        transaction.setAmount(transactionRequestDTO.getAmount());
        transaction.setTransactionDate(LocalDateTime.now());
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setDescription(transactionRequestDTO.getDescription());
        return transaction;

    }


}
