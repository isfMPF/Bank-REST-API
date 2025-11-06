package com.example.bankcards.service;

import com.example.bankcards.dto.requestDto.ChangePasswordRequestDTO;
import com.example.bankcards.dto.requestDto.UserRequestDTO;
import com.example.bankcards.dto.requestDto.UserUpdateRequestDTO;
import com.example.bankcards.dto.responseDto.CardBalanceResponseDTO;
import com.example.bankcards.dto.responseDto.CardResponseDTO;
import com.example.bankcards.dto.responseDto.JwtAuthenticationResponseDTO;
import com.example.bankcards.dto.responseDto.UserResponseDTO;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IUserService {

    User registerUser(UserRequestDTO requestDTO);

    User getUserById(Long id);

    Page<UserResponseDTO> getAllUsers(Pageable pageable);

    UserResponseDTO updateUser(Long id, UserUpdateRequestDTO dto);

    void deleteUser(Long id);

    void activateUser(Long id);

    void deactivateUser(Long id);

    List<CardResponseDTO> getAllCardsUser(Long userId);

    List<CardBalanceResponseDTO> getUserBalances(Long userId);

    User getUserByUsername(String username);

    void changeAdminPassword(ChangePasswordRequestDTO dto, Long userId);


}
