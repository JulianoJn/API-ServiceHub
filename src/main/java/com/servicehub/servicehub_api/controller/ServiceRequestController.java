package com.servicehub.servicehub_api.controller;

import com.servicehub.servicehub_api.dto.CreateServiceRequestDto;
import com.servicehub.servicehub_api.dto.ServiceRequestResponseDto;
import com.servicehub.servicehub_api.dto.UpdateRequestStatusDto;
import com.servicehub.servicehub_api.service.ServiceRequestService;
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
@RequestMapping("/api/v1/service-requests")
@Tag(name = "Ordens de Serviço", description = "Contratação e ciclo de vida das ordens")
public class ServiceRequestController {

    private final ServiceRequestService requestService;

    public ServiceRequestController(ServiceRequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    @Operation(summary = "Abrir ordem de serviço")
    public ResponseEntity<ServiceRequestResponseDto> criar(@Valid @RequestBody CreateServiceRequestDto dto,
                                                           Authentication authentication) {
        ServiceRequestResponseDto created = requestService.criar(dto, authentication.getName());
        URI location = URI.create("/api/v1/service-requests/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(summary = "Listar ordens do usuário autenticado")
    public ResponseEntity<Page<ServiceRequestResponseDto>> listar(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable,
            Authentication authentication) {
        return ResponseEntity.ok(requestService.listar(authentication.getName(), pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar ordem por ID")
    public ResponseEntity<ServiceRequestResponseDto> buscarPorId(@PathVariable Long id,
                                                                 Authentication authentication) {
        return ResponseEntity.ok(requestService.buscarPorId(id, authentication.getName()));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Atualizar status da ordem conforme máquina de estados")
    public ResponseEntity<ServiceRequestResponseDto> atualizarStatus(@PathVariable Long id,
                                                                     @Valid @RequestBody UpdateRequestStatusDto dto,
                                                                     Authentication authentication) {
        return ResponseEntity.ok(requestService.atualizarStatus(id, dto.status(), authentication.getName()));
    }
}