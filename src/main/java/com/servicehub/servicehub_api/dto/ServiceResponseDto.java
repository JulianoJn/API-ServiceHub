package com.servicehub.servicehub_api.dto;

import com.servicehub.servicehub_api.model.ServiceCategory;
import com.servicehub.servicehub_api.model.ServiceOffering;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServiceResponseDto(
        Long id,
        String title,
        String description,
        BigDecimal price,
        ServiceCategory category,
        Boolean active,
        Long providerId,
        String providerName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ServiceResponseDto from(ServiceOffering service) {
        return new ServiceResponseDto(
                service.getId(),
                service.getTitle(),
                service.getDescription(),
                service.getPrice(),
                service.getCategory(),
                service.getIsActive(),
                service.getProvider().getId(),
                service.getProvider().getFullName(),
                service.getCreatedAt(),
                service.getUpdatedAt()
        );
    }
}