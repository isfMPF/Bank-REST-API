package com.example.bankcards.mapper;

import com.example.bankcards.dto.requestDto.UserRequestDTO;
import com.example.bankcards.dto.responseDto.UserResponseDTO;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.RoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserMapper(RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponseDTO toUserResponseDTO(User user){

        UserResponseDTO dto = new UserResponseDTO();
        dto.setUsername(user.getUsername());
        dto.setLastName(user.getLastName());
        dto.setFirstName(user.getFirstName());
        dto.setMiddleName(user.getMiddleName());
        dto.setBirthday(user.getBirthday());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRole(user.getRole().getRole());

        return dto;
    }

    public User toUserEntity(UserRequestDTO dto){

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setLastName(dto.getLastName());
        user.setFirstName(dto.getFirstName());
        user.setMiddleName(dto.getMiddleName());
        user.setBirthday(dto.getBirthday());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        Role role = roleRepository.findByRole("USER")
                .orElseThrow(() -> new RuntimeException("Role USER not found"));
        user.setRole(role);
        user.setEnabled(true);

        return user;
    }

}
