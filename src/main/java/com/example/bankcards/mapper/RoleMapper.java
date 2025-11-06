package com.example.bankcards.mapper;

import com.example.bankcards.dto.responseDto.RoleResponseDTO;
import com.example.bankcards.entity.Role;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {

    public RoleResponseDTO toRoleResponseDTO(Role role){

        RoleResponseDTO dto = new RoleResponseDTO();
        dto.setRole(role.getRole());

        return dto;

    }

}
