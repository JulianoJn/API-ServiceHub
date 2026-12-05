package com.servicehub.servicehub_api.controller;

import com.servicehub.servicehub_api.dto.CreateReviewDto;
import com.servicehub.servicehub_api.dto.ReviewResponseDto;
import com.servicehub.servicehub_api.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Avaliações", description = "Avaliações de ordens concluídas e listagem por serviço")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/service-requests/{id}/reviews")
    @Operation(summary = "Avaliar ordem concluída")
    public ResponseEntity<ReviewResponseDto> avaliar(@PathVariable Long id,
                                                     @Valid @RequestBody CreateReviewDto dto,
                                                     Authentication authentication) {
        ReviewResponseDto created = reviewService.avaliar(id, dto, authentication.getName());
        URI location = URI.create("/api/v1/services/" + created.serviceId() + "/reviews");
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/services/{id}/reviews")
    @Operation(summary = "Listar avaliações de um serviço (público)")
    public ResponseEntity<Page<ReviewResponseDto>> listarPorServico(
            @PathVariable Long id,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(reviewService.listarPorServico(id, pageable));
    }
}