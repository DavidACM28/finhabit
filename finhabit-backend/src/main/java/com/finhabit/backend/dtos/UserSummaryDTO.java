package com.finhabit.backend.dtos;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record UserSummaryDTO(
        Long id,
        UUID uuid,
        String firstName,
        String lastName,
        String email,
        String username,
        String status,
        boolean enabled,
        Set<String> roles,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
