package com.servicehub.servicehub_api.dto;

import com.servicehub.servicehub_api.model.RequestStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateRequestStatusDto(
        @NotNull(message = "O novo status é obrigatório")
        RequestStatus status
) {}