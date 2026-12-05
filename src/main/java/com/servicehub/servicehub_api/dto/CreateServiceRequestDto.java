package com.servicehub.servicehub_api.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateServiceRequestDto(
        @NotNull(message = "O ID do serviço é obrigatório")
        @Positive(message = "O ID do serviço deve ser positivo")
        Long serviceId,

        @Future(message = "A data agendada deve estar no futuro")
        LocalDateTime scheduledAt,

        @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres")
        String notes
) {}