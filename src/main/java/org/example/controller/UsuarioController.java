package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.CambioRolRequest;
import org.example.dto.DetalleUsuarioRequest;
import org.example.dto.DetalleUsuarioResponse;
import org.example.dto.UsuarioResponse;
import org.example.entity.DetalleUsuario;
import org.example.exception.ResourceNotFoundException;
import org.example.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Indica que esta clase responde JSON directamente en sus endpoints
@RequestMapping("/usuarios")
@RequiredArgsConstructor // Inyecta UsuarioService por constructor automáticamente
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'TECNICO')")
    @PostMapping("/{usuarioId}/detalle-usuario")
    public ResponseEntity<DetalleUsuarioResponse> createDetalleUsuario(
            @PathVariable Long usuarioId,
            @Valid @RequestBody DetalleUsuarioRequest request
    ) {
        // Si el servicio devuelve null, se lanza excepción hacia el manejador global, porque no existe el usuario
        DetalleUsuarioResponse detalle = usuarioService
                .createDetalleUsuario(usuarioId, request)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el usuario con id " + usuarioId
                ));

        // Si es correcto, se devuuelve el estado correcto de cración con el cuerpo de DetalleUsuarioResponse
        return ResponseEntity.status(HttpStatus.CREATED).body(detalle);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'TECNICO')")
    @GetMapping("/{usuarioId}/detalle-usuario")
    public ResponseEntity<DetalleUsuarioResponse> findDetalleUsuario(
            @PathVariable Long usuarioId
    ) {
        DetalleUsuarioResponse detalle = usuarioService.findDetalleUsuario(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el detalle del usuario con id " + usuarioId
                ));

        return ResponseEntity.ok(detalle);
    }

    @PreAuthorize("hasRole('ADMIN')") // Spring añade "ROLE_" automáticamente -> comprueba ROLE_ADMIN
    @DeleteMapping("/{usuarioId}/detalle-usuario")
    public ResponseEntity<Void> deleteDetalleUsuario(@PathVariable Long usuarioId) {
        if (!usuarioService.deleteDetalleUsuario(usuarioId)) {
            throw new ResourceNotFoundException(
                    "No se encontró el detalle del usuario con id " + usuarioId
            );
        }

        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/rol")
    public ResponseEntity<UsuarioResponse> updateRol(
            @PathVariable Long id,
            @Valid @RequestBody CambioRolRequest request
    ) {
        UsuarioResponse response = usuarioService.updateRol(id, request.getRol())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el detalle del usuario con id " + id
                ));

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    // @RequestParam(required = false) permite filtrar con /usuarios?nombre=ana o listar todos con /usuarios
    public ResponseEntity<List<UsuarioResponse>> findAll(@RequestParam(required = false) String nombre) {
        List<UsuarioResponse> usuarios = (nombre != null && !nombre.isBlank())
                ? usuarioService.findByNombre(nombre.trim())
                : usuarioService.findAll();
        return ResponseEntity.ok(usuarios);
    }

}
