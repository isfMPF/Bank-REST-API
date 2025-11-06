package com.example.bankcards.dto.requestDto;

import com.example.bankcards.entity.enums.CardStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardRequestDTO {

    @NotBlank(message = "Номер карты не должен быть пустым")
    @Pattern(regexp = "\\d{16}", message = "Номер карты должен содержать ровно 16 цифр")
    private String cardNumber;
    @NotNull(message = "Id владельца карты обязателен")
    private Long ownerId;
    @NotNull(message = "Дата окончания действия карты обязательна")
    @Future(message = "Срок действия карты должен быть в будущем")
    private LocalDate expiryDate;
    @NotNull(message = "Баланс карты обязателен")
    @DecimalMin(value = "0.0", inclusive = true, message = "Баланс не может быть отрицательным")
    private BigDecimal balance;

}
