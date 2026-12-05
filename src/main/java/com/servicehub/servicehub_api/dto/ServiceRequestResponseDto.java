package com.servicehub.servicehub_api.dto;

import com.servicehub.servicehub_api.model.RequestStatus;
import com.servicehub.servicehub_api.model.ServiceRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ServiceRequestResponseDto(
        Long id,
        Long serviceId,
        String serviceTitle,
        Long clientId,
        String clientName,
        Long providerId,
        RequestStatus status,
        BigDecimal totalPrice,
        LocalDateTime scheduledAt,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static ServiceRequestResponseDto from(ServiceRequest req) {
        return new ServiceRequestResponseDto(
                req.getId(),
                req.getService().getId(),
                req.getService().getTitle(),
                req.getClient().getId(),
                req.getClient().getFullName(),
                req.getService().getProvider().getId(),
                req.getStatus(),
                req.getTotalPrice(),
                req.getScheduledAt(),
                req.getNotes(),
                req.getCreatedAt(),
                req.getUpdatedAt()
        );
    }
}