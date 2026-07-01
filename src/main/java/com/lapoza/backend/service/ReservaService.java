package com.lapoza.backend.service;

import com.lapoza.backend.model.*;
import com.lapoza.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CorreoService correoService;

    // ── Busca el usuario por ID ──
    public Usuario obtenerUsuarioPorId(Long usuarioId) {
        if (usuarioId == null) return null;
        return usuarioRepository.findById(usuarioId).orElse(null);
    }

    @Transactional
    public void registrarMesAcademia(AcademiaRequest request) {
        LocalDate hoy = LocalDate.now();
        int mesActual = hoy.getMonthValue();

        // 1. Obtener el usuario
        Usuario usuario = obtenerUsuarioPorId(request.getUsuarioId());

        String codigoGrupo = "ACAD-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        List<Reserva> nuevasReservas = new ArrayList<>();

        // 2. Generar todas las fechas del mes — cada dia con sus propias horas
        for (String diaNombre : request.getDias()) {
            DayOfWeek dayOfWeek = convertirNombreDia(diaNombre);
            LocalDate fechaBusqueda = hoy.with(TemporalAdjusters.firstInMonth(dayOfWeek));

            // Obtener las horas de ESTE dia especifico
            List<String> horasDelDia = null;
            if (request.getHorasPorDia() != null) {
                horasDelDia = request.getHorasPorDia().get(diaNombre);
            }
            if (horasDelDia == null || horasDelDia.isEmpty()) {
                horasDelDia = request.getHoras();
            }

            while (fechaBusqueda.getMonthValue() == mesActual) {
                for (String hora : horasDelDia) {
                    Reserva r = new Reserva();
                    r.setFecha(fechaBusqueda);
                    r.setHora(hora);
                    r.setUsuario(usuario);
                    r.setTipoReserva("Academia");
                    r.setCodigoReserva(codigoGrupo);
                    r.setEstado("Confirmado");
                    r.setNombreEvento("Entrenamiento Academia");
                    r.setTipo("Cancha Grande");
                    nuevasReservas.add(r);
                }
                fechaBusqueda = fechaBusqueda.plusWeeks(1);
            }
        }

        // 3. Guardar todas las reservas
        reservaRepository.saveAll(nuevasReservas);

        // 4. Enviar correo
        try {
            if (usuario != null && usuario.getCorreo() != null) {
                correoService.enviarConfirmacionReserva(
                    usuario.getCorreo(),
                    usuario.getNombre(),
                    codigoGrupo,
                    "Inscripcion Academia",
                    "Cancha Grande",
                    "Mes Completo",
                    "Varios horarios seleccionados",
                    "", "", "", "", ""
                );
            }
        } catch (Exception e) {
            System.err.println("Error enviando correo de academia: " + e.getMessage());
        }
    }

    private DayOfWeek convertirNombreDia(String dia) {
        switch (dia.toLowerCase()
                   .replace("\u00e9", "e").replace("\u00e1", "a")
                   .replace("\u00e3\u00a9", "e").replace("\u00e3\u00a1", "a")) {
            case "lunes":     return DayOfWeek.MONDAY;
            case "martes":    return DayOfWeek.TUESDAY;
            case "miercoles":
            case "miércoles": return DayOfWeek.WEDNESDAY;
            case "jueves":    return DayOfWeek.THURSDAY;
            case "viernes":   return DayOfWeek.FRIDAY;
            case "sabado":
            case "sábado":    return DayOfWeek.SATURDAY;
            case "domingo":   return DayOfWeek.SUNDAY;
            default: throw new IllegalArgumentException("Dia no valido: " + dia);
        }
    }
}