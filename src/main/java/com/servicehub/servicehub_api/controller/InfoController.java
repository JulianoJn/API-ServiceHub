package com.servicehub.servicehub_api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/info")
@Tag(name = "Info", description = "Informações e status da API ServiceHub")
public class InfoController {

    @GetMapping
    @Operation(summary = "Verificar se a API está no ar")
    public Map<String, Object> info() {
        return Map.of(
                "name", "ServiceHub API",
                "version", "1.0.0",
                "status", "OK"
        );
    }
}