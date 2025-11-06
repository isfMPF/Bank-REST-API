package com.example.bankcards.dto.responseDto;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.enums.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponseDTO {

    private String senderCard;
    private String receiverCard;
    private BigDecimal amount;
    private LocalDateTime transactionDate;
    private String  status;
    private String description;
}
