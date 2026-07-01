package com.lapoza.backend.model;

import java.util.List;
import java.util.Map;

public class AcademiaRequest {

    private List<String> dias;
    private List<String> horas;           // se mantiene por compatibilidad
    private Map<String, List<String>> horasPorDia;  // ← NUEVO: { "Lunes": ["06:00","07:30"], ... }
    private Long usuarioId;
    private String tipo;
    private String correo;
    private String nombre;
    private String mes;
    private String fechasClases;

    public AcademiaRequest() {}

    public List<String> getDias() { return dias; }
    public void setDias(List<String> dias) { this.dias = dias; }

    public List<String> getHoras() { return horas; }
    public void setHoras(List<String> horas) { this.horas = horas; }

    public Map<String, List<String>> getHorasPorDia() { return horasPorDia; }
    public void setHorasPorDia(Map<String, List<String>> horasPorDia) { this.horasPorDia = horasPorDia; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getMes() { return mes; }
    public void setMes(String mes) { this.mes = mes; }

    public String getFechasClases() { return fechasClases; }
    public void setFechasClases(String fechasClases) { this.fechasClases = fechasClases; }
}