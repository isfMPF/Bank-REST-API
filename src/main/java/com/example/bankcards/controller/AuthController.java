package com.example.bankcards.controller;


import com.example.bankcards.dto.requestDto.SignInRequestDTO;
import com.example.bankcards.dto.requestDto.UserRequestDTO;
import com.example.bankcards.dto.responseDto.JwtAuthenticationResponseDTO;
import com.example.bankcards.service.impl.AuthenticationServiceImpl;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {


    private final AuthenticationServiceImpl authenticationService;

    public AuthController(AuthenticationServiceImpl authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/sign-up")
    public ResponseEntity<String> signUp(@Valid @RequestBody UserRequestDTO request) {
        authenticationService.signUp(request);
        return ResponseEntity.ok("Регистрация прошла успешно. Авторизуйтесь!");
    }

    @PostMapping("/sign-in")
    public ResponseEntity<JwtAuthenticationResponseDTO> signIn(@Valid @RequestBody SignInRequestDTO request) {
        JwtAuthenticationResponseDTO responseDTO = authenticationService.signIn(request);
        return ResponseEntity.ok(responseDTO);

    }
}
