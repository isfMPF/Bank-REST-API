package com.example.bankcards.controller;

import com.example.bankcards.dto.requestDto.ChangePasswordRequestDTO;
import com.example.bankcards.dto.responseDto.*;
import com.example.bankcards.dto.requestDto.UserUpdateRequestDTO;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.impl.CardServiceImpl;
import com.example.bankcards.service.impl.UserServiceImpl;
import com.example.bankcards.util.PaginationUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserServiceImpl userService;


    public UserController(UserServiceImpl userService, CardServiceImpl cardService) {
        this.userService = userService;
    }


    /**
     * Получение всех пользователей — только для администратора
     */

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponseDTO<UserResponseDTO>> getAllUsers(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {

        Page<UserResponseDTO> users = userService.getAllUsers(pageable);

        return ResponseEntity.ok(PaginationUtils.toPagedResponse(users));
    }

    /**
     * Получение всех карт текущего пользователя
     */
    @GetMapping("/me/cards")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<CardResponseDTO>> getMyCards(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getUserByUsername(userDetails.getUsername());
        List<CardResponseDTO> cards = userService.getAllCardsUser(user.getId());
        return ResponseEntity.ok(cards);
    }


    /**
     * Получение балансов карт текущего пользователя
     */
    @GetMapping("/me/cards/balance")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<CardBalanceResponseDTO>> getMyBalances(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getUserByUsername(userDetails.getUsername());
        List<CardBalanceResponseDTO> balances = userService.getUserBalances(user.getId());
        return ResponseEntity.ok(balances);
    }

    /**
     * Активация пользователя — только администратор
     */
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> activateUser(@PathVariable Long id) {
        userService.activateUser(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Деактивация пользователя — только администратор
     */
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return ResponseEntity.noContent().build();
    }


    /**
     * Обновление своего профиля
     */
    @PatchMapping("/me")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> updateMyProfile(
            @RequestBody @Valid UserUpdateRequestDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.getUserByUsername(userDetails.getUsername());
        UserResponseDTO updatedUser = userService.updateUser(user.getId(), dto);
        return ResponseEntity.ok(updatedUser);
    }


    /**
     * Изменение пароля администратора
     */

    @PostMapping("/admin/changePassword")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> updatePassword(
                            @Valid @RequestBody ChangePasswordRequestDTO dto,
                            @AuthenticationPrincipal UserDetails userDetails){

        User user = userService.getUserByUsername(userDetails.getUsername());
        userService.changeAdminPassword(dto, user.getId());
        return ResponseEntity.ok("Пароль успешно изменён");
    }

    /**
     * Удаление пользователя — только администратор
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }


}
