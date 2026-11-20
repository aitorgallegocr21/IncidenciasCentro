package org.example.repository;

import org.example.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
// JpaRepository<Entidad, TipoDelId> ya incluye CRUD básico (findAll, findById, save, delete...)
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Spring Data genera la consulta SQL automáticamente a partir del nombre del método
    List<Usuario> findByNombreContainingIgnoreCase(String nombre);

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByDniIgnoreCase(String dni);
}
