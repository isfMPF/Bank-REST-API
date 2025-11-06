package com.example.bankcards.util;

import com.example.bankcards.dto.responseDto.PagedResponseDTO;
import org.springframework.data.domain.Page;

public class PaginationUtils {

    private PaginationUtils() {}

    public static <T> PagedResponseDTO<T> toPagedResponse(Page<T> page) {
        return new PagedResponseDTO<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
