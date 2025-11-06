package com.example.bankcards.controller;

import com.example.bankcards.dto.requestDto.TransactionRequestDTO;
import com.example.bankcards.dto.responseDto.TransactionResponseDTO;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.impl.TransactionServiceImpl;
import com.example.bankcards.service.impl.UserServiceImpl;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transfer")
public class TransactionController {

    private final TransactionServiceImpl transactionService;
    private final UserServiceImpl userService;

    public TransactionController(TransactionServiceImpl transactionService, UserServiceImpl userService) {
        this.transactionService = transactionService;
        this.userService = userService;
    }


    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<TransactionResponseDTO> transfer(@Valid @RequestBody TransactionRequestDTO dto,
                                                           @AuthenticationPrincipal UserDetails userDetails){
        User user = userService.getUserByUsername(userDetails.getUsername());
        TransactionResponseDTO transaction = transactionService.transfer(dto, user.getId());
        return ResponseEntity.ok(transaction);
    }
}
