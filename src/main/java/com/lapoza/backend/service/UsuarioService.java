package com.lapoza.backend.service;

import com.lapoza.backend.model.Usuario;
import com.lapoza.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repo;

    public boolean existePorCorreo(String correo) {
        return repo.findByCorreo(correo).isPresent();
    }

    public Usuario guardarUsuario(Usuario usuario) {
        return repo.save(usuario);
    }

    public Optional<Usuario> buscarPorCorreo(String correo) {
        return repo.findByCorreo(correo);
    }

    @Transactional
    public Usuario obtenerOCrearUsuarioGoogle(String correo, String nombre) {
        return repo.findByCorreo(correo)
            .orElseGet(() -> {
                Usuario nuevo = new Usuario();
                nuevo.setCorreo(correo);
                nuevo.setNombre(nombre);
                nuevo.setPassword("GOOGLE_AUTH");
                nuevo.setTipoUsuario("usuario");
                nuevo.setTelefono("999999999");
                return repo.save(nuevo);
            });
    }
}