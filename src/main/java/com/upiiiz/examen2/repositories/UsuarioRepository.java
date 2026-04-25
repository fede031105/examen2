package com.upiiiz.examen2.repositories;

import com.upiiiz.examen2.entities.Usuario;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends CrudRepository<Usuario, Long> {

    // Spring crea automáticamente el "SELECT * FROM usuarios WHERE email = ?"
    Optional<Usuario> findByEmail(String email);
}