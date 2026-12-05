package com.servicehub.servicehub_api.dto;

import com.servicehub.servicehub_api.model.Review;

import java.time.LocalDateTime;

public record ReviewResponseDto(
        Long id,
        Long requestId,
        Long serviceId,
        Long reviewerId,
        String reviewerName,
        Short rating,
        String comment,
        LocalDateTime createdAt
) {
    public static ReviewResponseDto from(Review review) {
        return new ReviewResponseDto(
                review.getId(),
                review.getRequest().getId(),
                review.getRequest().getService().getId(),
                review.getReviewer().getId(),
                review.getReviewer().getFullName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}