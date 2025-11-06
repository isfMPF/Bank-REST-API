package com.example.bankcards.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class CardBalanceResponseDTO {

    private String cardNumber;
    private BigDecimal balance;
}
