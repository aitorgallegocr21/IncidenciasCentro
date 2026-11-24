package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.CambioEstadoRequest;
import org.example.dto.IncidenciaRequest;
import org.example.dto.IncidenciaResponse;
import org.example.service.IncidenciaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
        return ResponseEntity.status(HttpStatus.CREATED).body(
                incidenciaService.createIncidencia(request, authentication)
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'TECNICO')")
    @GetMapping
    public ResponseEntity<List<IncidenciaResponse>> findAll(Authentication authentication) {
        return ResponseEntity.status(HttpStatus.OK).body(
                incidenciaService.findAll(authentication)
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'TECNICO')")
    @GetMapping("/{id}")
    public ResponseEntity<IncidenciaResponse> findById(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(incidenciaService.findById(id, authentication));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'TECNICO')")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<IncidenciaResponse> updateEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambioEstadoRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(
            incidenciaService.updateEstado(id, request, authentication)
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(
            Authentication authentication,
            @PathVariable Long id
    ) {
        incidenciaService.deleteById(id, authentication);
        return ResponseEntity.noContent().build();
    }

}
