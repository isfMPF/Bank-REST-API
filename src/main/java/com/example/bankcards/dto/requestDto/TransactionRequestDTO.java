package com.example.bankcards.dto.requestDto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequestDTO {

    @NotBlank(message = "Номер карты отправителя обязателен")
    @Size(min = 16, max = 16, message = "Номер карты должен быть 16 цифр")
    private String senderCard;

    @NotBlank(message = "Номер карты получателя обязателен")
    @Size(min = 16, max = 16, message = "Номер карты должен быть 16 цифр")
    private String receiverCard;

    @NotNull(message = "Сумма перевода обязательна")
    @DecimalMin(value = "0.01", message = "Сумма должна быть больше 0")
    private BigDecimal amount;

    private String description;
}
