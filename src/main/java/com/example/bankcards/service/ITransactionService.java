package com.example.bankcards.service;

import com.example.bankcards.dto.requestDto.TransactionRequestDTO;
import com.example.bankcards.dto.responseDto.TransactionResponseDTO;
import com.example.bankcards.entity.Card;

import java.util.List;

public interface ITransactionService {

    TransactionResponseDTO transfer (TransactionRequestDTO transactionRequestDTO, Long userId);



}
