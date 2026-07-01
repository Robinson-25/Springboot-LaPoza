/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.lapoza.backend.repository;

import com.lapoza.backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca un usuario por su correo electrónico. Es fundamental para validar
     * si el correo ya existe durante el registro.
     */
    Optional<Usuario> findByCorreo(String correo);

    /**
     * Busca un usuario por correo y contraseña. 
     * Nota: En Spring Data JPA, el nombre debe coincidir exacto con los atributos
     * de tu modelo (Correo y Password).
     */
    Optional<Usuario> findByCorreoAndPassword(String correo, String password);
}