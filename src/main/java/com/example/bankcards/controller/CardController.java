package com.example.bankcards.controller;

import com.example.bankcards.dto.responseDto.PagedResponseDTO;
import com.example.bankcards.dto.requestDto.CardRequestDTO;
import com.example.bankcards.dto.responseDto.CardResponseDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.service.impl.CardServiceImpl;
import com.example.bankcards.util.PaginationUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cards")
public class CardController {

    private final CardServiceImpl cardService;
    private final CardMapper cardMapper;

    public CardController(CardServiceImpl cardService, CardMapper cardMapper) {
        this.cardService = cardService;
        this.cardMapper = cardMapper;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDTO<CardResponseDTO>> getAllCards(
            @PageableDefault(size = 10, sort = "id") Pageable pageable){

      Page<CardResponseDTO> cards = cardService.getAllCards(pageable);

        return ResponseEntity.ok(PaginationUtils.toPagedResponse(cards));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponseDTO> createCard(@Valid @RequestBody CardRequestDTO cardRequestDTO){

        Card savedCard = cardService.createCard(cardRequestDTO);
        CardResponseDTO responseDTO = cardMapper.toCardResponseDTO(savedCard);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);

    }

    @PatchMapping("/activate/{cardNumber}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> activateCard(@PathVariable String cardNumber){
        cardService.activeCard(cardNumber);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/deactivate/{cardNumber}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateCard(@PathVariable String cardNumber){
        cardService.blockCard(cardNumber);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/delete/{cardNumber}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCard(@PathVariable String cardNumber){
        cardService.deleteCardByNumber(cardNumber);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/owner/{ownerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDTO<CardResponseDTO>> getAllCardsByOwnerId(
                            @PathVariable Long ownerId,
                            @PageableDefault(size = 10, sort = "id") Pageable pageable){

        Page<CardResponseDTO> cardResponseDTOS = cardService.getCardsByOwnerId(ownerId,pageable);

        return ResponseEntity.ok(PaginationUtils.toPagedResponse(cardResponseDTOS));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponseDTO> searchCardByNumber(@RequestParam String cardNumber){
        Card card = cardService.findCardByNumber(cardNumber);
        CardResponseDTO responseDTO = cardMapper.toCardResponseDTO(card);
        return ResponseEntity.ok(responseDTO);
    }





}
