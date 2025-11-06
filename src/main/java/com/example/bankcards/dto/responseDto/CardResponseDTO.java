package com.example.bankcards.dto.responseDto;

import com.example.bankcards.entity.enums.CardStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CardResponseDTO {

    private String cardNumber;
    private String owner;
    private LocalDate expiryDate;
    private String status;
    private BigDecimal balance;

}
