package com.tecnm.merida.restaurant_backend.domain.service;

import com.tecnm.merida.restaurant_backend.persistence.crud.UsuarioCrudRepository;
import com.tecnm.merida.restaurant_backend.persistence.entity.Usuario;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioCrudRepository usuarioCrudRepository;

    public UserDetailsServiceImpl(UsuarioCrudRepository usuarioCrudRepository) {
        this.usuarioCrudRepository = usuarioCrudRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioCrudRepository.findByCorreoElectronico(username)
                .or(() -> usuarioCrudRepository.findById(username))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
            throw new UsernameNotFoundException("El usuario no tiene una contraseña configurada");
        }

        return new User(username, usuario.getPassword(), Collections.emptyList());
    }
}