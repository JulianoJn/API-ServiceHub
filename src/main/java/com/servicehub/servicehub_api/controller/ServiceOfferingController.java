package com.servicehub.servicehub_api.controller;

import com.servicehub.servicehub_api.dto.ServiceRequestDto;
import com.servicehub.servicehub_api.dto.ServiceResponseDto;
import com.servicehub.servicehub_api.service.ServiceOfferingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/services")
@Tag(name = "Serviços", description = "Catálogo e publicação de serviços do ServiceHub")
public class ServiceOfferingController {

    private final ServiceOfferingService serviceOfferingService;

    public ServiceOfferingController(ServiceOfferingService serviceOfferingService) {
        this.serviceOfferingService = serviceOfferingService;
    }

    @GetMapping
    @Operation(summary = "Listar serviços ativos paginados")
    public ResponseEntity<Page<ServiceResponseDto>> listar(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(serviceOfferingService.listarAtivos(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar serviço por ID")
    public ResponseEntity<ServiceResponseDto> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(serviceOfferingService.buscarPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('PROVIDER')")
    @Operation(summary = "Publicar novo serviço (apenas prestador)")
    public ResponseEntity<ServiceResponseDto> criar(@Valid @RequestBody ServiceRequestDto dto,
                                                    Authentication authentication) {
        ServiceResponseDto created = serviceOfferingService.criar(dto, authentication.getName());
        URI location = URI.create("/api/v1/services/" + created.id());
        return ResponseEntity.created(location).body(created);
    }
}