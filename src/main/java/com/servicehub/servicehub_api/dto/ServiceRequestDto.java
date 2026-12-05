package com.servicehub.servicehub_api.dto;

import com.servicehub.servicehub_api.model.ServiceCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ServiceRequestDto(
        @NotBlank(message = "O título é obrigatório")
        @Size(min = 3, max = 150, message = "O título deve ter entre 3 e 150 caracteres")
        String title,

        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres")
        String description,

        @NotNull(message = "O preço é obrigatório")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
        @DecimalMax(value = "99999999.99", message = "O preço excede o limite permitido")
        BigDecimal price,

        @NotNull(message = "A categoria é obrigatória")
        ServiceCategory category
) {}