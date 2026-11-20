package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.dto.CambioRolRequest;
import org.example.dto.DetalleUsuarioRequest;
import org.example.dto.DetalleUsuarioResponse;
import org.example.dto.UsuarioResponse;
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

    // TODO (Seguridad): comprobar que usuarioId pertenece al usuario autenticado o es ADMIN (evitar IDOR)
    @PostMapping("/{usuarioId}/detalle-usuario")
    public ResponseEntity<DetalleUsuarioResponse> createDetalleUsuario(
            @PathVariable Long usuarioId, // Toma {usuarioId} de la URL
            @Valid @RequestBody DetalleUsuarioRequest request // @Valid activa las validaciones del DTO antes de ejecutar el método
    ) {
        return usuarioService.createDetalleUsuario(usuarioId, request)
                .map(detalle -> ResponseEntity.status(HttpStatus.CREATED).body(detalle))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // TODO (Seguridad): comprobar que usuarioId pertenece al usuario autenticado o es ADMIN (evitar IDOR)
    @GetMapping("/{usuarioId}/detalle-usuario")
    public ResponseEntity<DetalleUsuarioResponse> findDetalleUsuario(@PathVariable Long usuarioId) {
        return usuarioService.findDetalleUsuario(usuarioId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADMIN')") // Spring añade "ROLE_" automáticamente -> comprueba ROLE_ADMIN
    @DeleteMapping("/{usuarioId}/detalle-usuario")
    public ResponseEntity<Void> deleteDetalleUsuario(@PathVariable Long usuarioId) {
        return usuarioService.deleteDetalleUsuario(usuarioId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/rol")
    public ResponseEntity<UsuarioResponse> updateRol(
            @PathVariable Long id,
            @Valid @RequestBody CambioRolRequest request
    ) {
        return usuarioService.updateRol(id, request.getRol())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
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
