package com.example.bankcards.service.impl;

import com.example.bankcards.security.JwtService;
import com.example.bankcards.dto.requestDto.SignInRequestDTO;
import com.example.bankcards.dto.requestDto.UserRequestDTO;
import com.example.bankcards.dto.responseDto.JwtAuthenticationResponseDTO;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.UserDetailsServiceImpl;
import com.example.bankcards.service.IAuthenticationService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationServiceImpl implements IAuthenticationService {

    private final UserServiceImpl userService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;

    public AuthenticationServiceImpl(UserServiceImpl userService, JwtService jwtService, AuthenticationManager authenticationManager, UserDetailsServiceImpl userDetailsService, UserRepository userRepository) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
    }

    public void signUp(UserRequestDTO userRequestDTO){
        userService.registerUser(userRequestDTO);
    }

    public JwtAuthenticationResponseDTO signIn(SignInRequestDTO dto){

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                dto.getUsername(),
                dto.getPassword()
        ));

        User user = userRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));

        var jwt = jwtService.generateToken(user);
        return new JwtAuthenticationResponseDTO(jwt);
    }
}
