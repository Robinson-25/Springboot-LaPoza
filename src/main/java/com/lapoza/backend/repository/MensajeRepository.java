/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.lapoza.backend.repository;

import com.lapoza.backend.model.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {
    // Aquí ya tienes todos los métodos básicos como save()
}
