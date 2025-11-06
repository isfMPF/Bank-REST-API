package com.example.bankcards.mapper;

import com.example.bankcards.dto.requestDto.CardRequestDTO;
import com.example.bankcards.dto.responseDto.CardResponseDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.util.MaskCardsNumber;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CardMapper {

    public CardResponseDTO toCardResponseDTO(Card card){

        CardResponseDTO dto = new CardResponseDTO();


        dto.setCardNumber(MaskCardsNumber.MaskCardNumber(card.getCardNumber()));
        dto.setOwner(card.getOwner().getLastName() + " " +
                card.getOwner().getFirstName() + " " +
                card.getOwner().getMiddleName());
        dto.setExpiryDate(card.getExpiryDate());
        dto.setStatus(card.getStatus().name());
        dto.setBalance(card.getBalance());
        return dto;
    }

    public Card toEntity(CardRequestDTO dto){

         Card card = new Card();
         card.setCardNumber(dto.getCardNumber());
         card.setExpiryDate(dto.getExpiryDate());
         card.setBalance(dto.getBalance());
         return card;

    }

    public List<CardResponseDTO> toCardResponseDTOList(List<Card> cards){
        return cards.stream()
                .map(this::toCardResponseDTO)
                .collect(Collectors.toList());
    }
}
