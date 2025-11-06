package com.example.bankcards.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDTO {

    private String username;
    private String lastName;
    private String firstName;
    private String middleName;
    private LocalDate birthday;
    private String phoneNumber;
    private String role;

}
