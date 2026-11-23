package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.IncidenciaRequest;
import org.example.dto.IncidenciaResponse;
import org.example.service.IncidenciaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/incidencias")
@RequiredArgsConstructor
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'TECNICO')")
    @PostMapping
    public ResponseEntity<IncidenciaResponse> createIncidencia(
            @Valid @RequestBody IncidenciaRequest request,
            Authentication authentication
    ) {
        IncidenciaResponse response =
                incidenciaService.createIncidencia(request, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
