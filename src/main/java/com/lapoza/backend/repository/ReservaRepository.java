/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.lapoza.backend.repository;

import com.lapoza.backend.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    
       List<Reserva> findByFecha(LocalDate fecha);


    // ── NUEVO: busca todas las reservas de una fecha específica ──
    List<Reserva> findByFechaAndTipo(LocalDate fecha, String tipo);
    
    List<Reserva> findByUsuarioId(Long usuarioId);
    
    List<Reserva> findByFechaAndEstadoNot(LocalDate fecha, String estado);

}