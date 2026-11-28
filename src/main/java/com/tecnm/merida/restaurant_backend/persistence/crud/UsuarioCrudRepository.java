package com.tecnm.merida.restaurant_backend.persistence.crud;

import com.tecnm.merida.restaurant_backend.persistence.entity.Usuario;
import org.springframework.data.repository.CrudRepository;
import java.util.Optional;

public interface UsuarioCrudRepository extends CrudRepository<Usuario, String> {
    Optional<Usuario> findByCorreoElectronico(String correoElectronico);
    boolean existsByCorreoElectronico(String correoElectronico);
}