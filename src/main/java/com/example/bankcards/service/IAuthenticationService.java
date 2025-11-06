package com.example.bankcards.service;

import com.example.bankcards.dto.requestDto.SignInRequestDTO;
import com.example.bankcards.dto.requestDto.UserRequestDTO;
import com.example.bankcards.dto.responseDto.JwtAuthenticationResponseDTO;

public interface IAuthenticationService {

    void signUp(UserRequestDTO userRequestDTO);

    JwtAuthenticationResponseDTO signIn(SignInRequestDTO dto);

}
