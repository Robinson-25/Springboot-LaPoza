package com.lapoza.backend.controller;

import com.lapoza.backend.model.*;
import com.lapoza.backend.repository.ReservaRepository;
import com.lapoza.backend.service.ReservaService;
import com.lapoza.backend.service.CorreoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/reservas")
@CrossOrigin(origins = "*")
public class ReservaController {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private CorreoService correoService;

    @GetMapping
    public List<Reserva> listarTodas() {
        return reservaRepository.findAll();
    }

    // Obtener reservas por fecha
    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<?> obtenerPorFecha(
        @PathVariable String fecha,
        @RequestParam(required = false) String tipo) {
        try {
            LocalDate localDate = LocalDate.parse(fecha);
            List<Reserva> reservas;
            if (tipo != null && !tipo.isEmpty()) {
                reservas = reservaRepository.findByFechaAndTipo(localDate, tipo);
            } else {
                // ✅ Excluir las CANCELADAS para que el horario quede disponible
                reservas = reservaRepository.findByFechaAndEstadoNot(localDate, "CANCELADA");
            }
            return ResponseEntity.ok(reservas);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // Registro de Academia
    @PostMapping("/academia")
    public ResponseEntity<?> guardarAcademia(@RequestBody AcademiaRequest request) {
        try {
            reservaService.registrarMesAcademia(request);
            return ResponseEntity.ok(Collections.singletonMap("message", "Academia registrada correctamente"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // Registro de Reservas Multiples (Eventos/Campeonatos)
    @PostMapping("/multiple")
    public ResponseEntity<?> guardarMultiplesReservas(@RequestBody List<Reserva> reservas) {
        if (reservas == null || reservas.isEmpty()) {
            return ResponseEntity.badRequest().body("La lista esta vacia");
        }
        try {
            for (Reserva reserva : reservas) {
                if (reserva.getUsuario() != null && reserva.getUsuario().getId() != null) {
                    Usuario usuario = reservaService.obtenerUsuarioPorId(reserva.getUsuario().getId());
                    reserva.setUsuario(usuario);
                    if (usuario != null) {
                        reserva.setNombreCliente(usuario.getNombre());
                        reserva.setCorreoCliente(usuario.getCorreo());
                        reserva.setTelefonoCliente(usuario.getTelefono());
                    }
                }
                if (reserva.getEstado() == null) reserva.setEstado("Pendiente");
                if (reserva.getCodigoReserva() == null || reserva.getCodigoReserva().isEmpty()) {
                    reserva.setCodigoReserva("LP-M-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase());
                }
            }

            List<Reserva> guardadas = reservaRepository.saveAll(reservas);

            try {
                Reserva r1 = guardadas.get(0);
                if (r1.getUsuario() != null && r1.getUsuario().getCorreo() != null) {
                    correoService.enviarConfirmacionReserva(
                        r1.getUsuario().getCorreo(),
                        r1.getUsuario().getNombre(),
                        r1.getCodigoReserva(),
                        r1.getTipoReserva(),
                        r1.getTipo(),
                        r1.getFecha().toString(),
                        "Reserva Multiple / Evento",
                        "", "",
                        r1.getImplementos() != null ? r1.getImplementos() : "Ninguno",
                        "", ""
                    );
                }
            } catch (Exception e) {
                System.err.println("Error enviando correo multiple: " + e.getMessage());
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(guardadas);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // Registro de Reserva Normal
    @PostMapping
    public ResponseEntity<?> guardarReserva(@RequestBody Reserva reserva) {
        try {
            if (reserva.getUsuario() != null && reserva.getUsuario().getId() != null) {
                Usuario usuarioConfirmado = reservaService.obtenerUsuarioPorId(reserva.getUsuario().getId());
                reserva.setUsuario(usuarioConfirmado);
                if (usuarioConfirmado != null) {
                reserva.setNombreCliente(usuarioConfirmado.getNombre());
                reserva.setCorreoCliente(usuarioConfirmado.getCorreo());
                reserva.setTelefonoCliente(usuarioConfirmado.getTelefono());
                }
            }

            if (reserva.getCodigoReserva() == null || reserva.getCodigoReserva().isEmpty()) {
                reserva.setCodigoReserva("LP-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase());
            }

            if (reserva.getEstado() == null) reserva.setEstado("Pendiente");

            Reserva guardada = reservaRepository.save(reserva);

            try {
                if (guardada.getUsuario() != null && guardada.getUsuario().getCorreo() != null) {
                    String tipoDisplay = guardada.getTipoReserva() != null ? guardada.getTipoReserva() : "Uso de cancha";
                    correoService.enviarConfirmacionReserva(
                        guardada.getUsuario().getCorreo(),
                        guardada.getUsuario().getNombre(),
                        guardada.getCodigoReserva(),
                        tipoDisplay,
                        guardada.getTipo(),
                        guardada.getFecha().toString(),
                        guardada.getHora(),
                        "", "",
                        guardada.getImplementos() != null ? guardada.getImplementos() : "Ninguno",
                        "", ""
                    );
                }
            } catch (Exception e) {
                System.err.println("Error enviando correo individual: " + e.getMessage());
            }

            return new ResponseEntity<>(guardada, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ✅ Obtener reservas del usuario logueado
    @GetMapping("/mis-reservas")
    public ResponseEntity<?> getMisReservas(@RequestParam Long usuarioId) {
        try {
            List<Reserva> reservas = reservaRepository.findByUsuarioId(usuarioId);
            return ResponseEntity.ok(reservas);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // ✅ Cancelar una reserva
    @PutMapping("/cancelar/{id}")
    public ResponseEntity<?> cancelarReserva(@PathVariable Long id) {
        try {
            Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reserva no encontrada"));
            reserva.setEstado("CANCELADA");
            reservaRepository.save(reserva);
            return ResponseEntity.ok("Reserva cancelada correctamente");
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
}