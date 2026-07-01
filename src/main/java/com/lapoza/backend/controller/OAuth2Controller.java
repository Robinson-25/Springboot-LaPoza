/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.lapoza.backend.controller;

import com.lapoza.backend.model.Usuario;
import com.lapoza.backend.repository.UsuarioRepository;
import com.lapoza.backend.service.UsuarioService; // IMPORTANTE: Agregamos esta línea
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class OAuth2Controller {

    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired 
    private UsuarioService usuarioService;

    @GetMapping("/usuarios/me")
    public Usuario getCurrentUser(@AuthenticationPrincipal OAuth2User oauth2User) {
        if (oauth2User == null) {
            return null;
        }

        String email  = oauth2User.getAttribute("email");
        String nombre = oauth2User.getAttribute("name");
        
        // Usamos el servicio que ya tiene la lógica de "buscar o crear"
        // Esto asegura que siempre devuelva un usuario con un ID válido de tu base de datos
        return usuarioService.obtenerOCrearUsuarioGoogle(email, nombre);
    }
}