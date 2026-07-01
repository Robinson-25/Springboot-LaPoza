package com.lapoza.backend.controller;

import com.lapoza.backend.util.DjangoPasswordUtils;
import com.lapoza.backend.model.Usuario;
import com.lapoza.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@RestController
@RequestMapping("/usuarios")
// IMPORTANTE: Verifica que el puerto 5173 sea el de tu Vite/React
@CrossOrigin(origins = "*") 
public class UsuarioController {

    @Autowired
    private UsuarioRepository repo;

    // 1. OBTENER TODOS LOS USUARIOS
    @GetMapping
    public List<Usuario> listar() {
        return repo.findAll();
    }

    // 2. REGISTRAR USUARIO (Con Auto-Login)
    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody Usuario nuevoUsuario) {
        try {
            // Verificar si el correo ya existe
            Optional<Usuario> existente = repo.findByCorreo(nuevoUsuario.getCorreo());
            
            if (existente.isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "El correo electrónico ya está registrado"));
            }
            
            // Guardar el usuario en la base de datos
            Usuario usuarioGuardado = repo.save(nuevoUsuario);
            
            // RETORNAR EL OBJETO COMPLETO: Esto permite que React lo guarde en localStorage
            return ResponseEntity.ok(usuarioGuardado);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error al procesar el registro en el servidor"));
        }
    }

    // 3. LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario datos) {
        try {
            Optional<Usuario> usuarioEncontrado = repo.findByCorreo(datos.getCorreo());

            if (usuarioEncontrado.isPresent()) {
                Usuario user = usuarioEncontrado.get();
                
                // Verificamos si la contraseña coincide
                if (user.getPassword().equals(datos.getPassword()) || DjangoPasswordUtils.verificar(datos.getPassword(), user.getPassword())) {
                    return ResponseEntity.ok(user); // Retorna el usuario completo
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(Map.of("message", "Contraseña incorrecta."));
                }
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "El correo electrónico no existe."));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error en el servidor al intentar iniciar sesión"));
        }
    }
}