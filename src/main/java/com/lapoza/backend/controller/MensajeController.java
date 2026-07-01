/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.lapoza.backend.controller;

import com.lapoza.backend.model.Mensaje;
import com.lapoza.backend.repository.MensajeRepository;
import com.lapoza.backend.service.CorreoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mensajes")
@CrossOrigin(origins = "http://localhost:3000")
public class MensajeController {

    @Autowired
    private MensajeRepository mensajeRepository;

    @Autowired
    private CorreoService correoService;

    @PostMapping
    public Mensaje guardarMensaje(@RequestBody Mensaje mensaje) {
        // Guardar en la base de datos
        Mensaje mensajeGuardado = mensajeRepository.save(mensaje);

        // Enviar correo (si tienes el servicio configurado)
        try {
            correoService.enviarCorreo(
                mensaje.getNombres(),
                mensaje.getCorreo(),
                mensaje.getTelefono(),
                mensaje.getMensaje()
            );
        } catch (Exception e) {
            System.out.println("Error al enviar correo: " + e.getMessage());
        }

        return mensajeGuardado;
    }
}