package com.finhabit.backend.dtos;

public record AuthResponseDTO(
        String accessToken,
        String tokenType,
        UserSummaryDTO user
) {
}
