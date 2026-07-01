/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.lapoza.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDate;
import java.util.Arrays;

@Service
public class CorreoService {

    @Autowired
    private JavaMailSender mailSender;

    public void enviarCorreo(String nombre, String correo, String telefono, String mensaje) {
        try {
            MimeMessage mail = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mail, true);
            helper.setFrom("robinsonwelkinbiktuchumpi@gmail.com");
            helper.setTo("robinsonwelkinbiktuchumpi@gmail.com");
            helper.setSubject("📩 Nuevo mensaje de contacto");

            String contenido = "<div style='font-family:Arial,sans-serif; max-width:560px; margin:0 auto; background:#ffffff; border-radius:12px; overflow:hidden; border:1px solid #e2e8f0;'>"
                + "<div style='background:linear-gradient(135deg,#1a365d 0%,#2b6cb0 100%); padding:32px 32px 24px; text-align:center;'>"
                + "<div style='font-size:32px; margin-bottom:8px;'>&#9993;</div>"
                + "<h1 style='color:#ffffff; font-size:22px; margin:0; font-weight:normal; letter-spacing:0.5px;'>Nuevo mensaje recibido</h1>"
                + "<p style='color:#bee3f8; font-size:13px; margin:6px 0 0;'>Sistema de Contacto &mdash; La Poza</p>"
                + "</div>"
                + "<div style='padding:28px 32px;'>"
                + "<p style='color:#4a5568; font-size:14px; margin:0 0 20px;'>Alguien ha enviado un mensaje a trav&eacute;s del formulario de contacto. Aqu&iacute; est&aacute;n los detalles:</p>"
                + "<div style='background:#f7fafc; border-radius:8px; border:1px solid #e2e8f0; overflow:hidden; margin-bottom:20px;'>"
                + "<table style='width:100%; border-collapse:collapse; font-size:14px;'>"
                + "<tr style='border-bottom:1px solid #e2e8f0;'>"
                + "<td style='padding:13px 16px; color:#718096; font-weight:bold; width:110px; white-space:nowrap;'>&#128100;&nbsp;Nombre</td>"
                + "<td style='padding:13px 16px; color:#2d3748;'>" + nombre + "</td>"
                + "</tr>"
                + "<tr style='border-bottom:1px solid #e2e8f0;'>"
                + "<td style='padding:13px 16px; color:#718096; font-weight:bold; white-space:nowrap;'>&#128140;&nbsp;Correo</td>"
                + "<td style='padding:13px 16px;'><a href='mailto:" + correo + "' style='color:#2b6cb0; text-decoration:none;'>" + correo + "</a></td>"
                + "</tr>"
                + "<tr>"
                + "<td style='padding:13px 16px; color:#718096; font-weight:bold; white-space:nowrap;'>&#128241;&nbsp;Tel&eacute;fono</td>"
                + "<td style='padding:13px 16px; color:#2d3748;'>" + telefono + "</td>"
                + "</tr>"
                + "</table>"
                + "</div>"
                + "<div style='background:#ebf8ff; border-left:4px solid #2b6cb0; border-radius:0 8px 8px 0; padding:16px 20px; margin-bottom:28px;'>"
                + "<p style='color:#718096; font-size:11px; margin:0 0 6px; text-transform:uppercase; letter-spacing:0.8px; font-weight:bold;'>Mensaje</p>"
                + "<p style='color:#2d3748; font-size:15px; margin:0; line-height:1.7; font-style:italic;'>&ldquo;" + mensaje + "&rdquo;</p>"
                + "</div>"
                + "<div style='text-align:center;'>"
                + "<a href='mailto:" + correo + "' style='display:inline-block; background:#2b6cb0; color:#ffffff; padding:11px 28px; border-radius:6px; text-decoration:none; font-size:14px; font-weight:bold;'>&#128172;&nbsp;Responder al cliente</a>"
                + "</div>"
                + "</div>"
                + "<div style='background:#f7fafc; border-top:1px solid #e2e8f0; padding:16px 32px; text-align:center;'>"
                + "<p style='color:#a0aec0; font-size:12px; margin:0;'>La Poza &middot; Sistema de contacto autom&aacute;tico</p>"
                + "</div>"
                + "</div>";

            helper.setText(contenido, true);
            helper.setReplyTo(correo);
            mailSender.send(mail);
            enviarConfirmacion(correo, nombre);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void enviarConfirmacion(String correo, String nombre) {
        try {
            MimeMessage mail = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mail, true);
            helper.setFrom("robinsonwelkinbiktuchumpi@gmail.com");
            helper.setTo(correo);
            helper.setSubject("✅ Hemos recibido tu mensaje");

            String contenido = "<div style='font-family:Arial,sans-serif; max-width:560px; margin:0 auto; background:#ffffff; border-radius:12px; overflow:hidden; border:1px solid #e2e8f0;'>"
                + "<div style='background:linear-gradient(135deg,#1a4731 0%,#276749 100%); padding:32px 32px 24px; text-align:center;'>"
                + "<div style='font-size:36px; margin-bottom:8px;'>&#10003;</div>"
                + "<h1 style='color:#ffffff; font-size:22px; margin:0; font-weight:normal; letter-spacing:0.5px;'>&#161;Mensaje recibido!</h1>"
                + "<p style='color:#9ae6b4; font-size:13px; margin:6px 0 0;'>La Poza &mdash; Confirmaci&oacute;n autom&aacute;tica</p>"
                + "</div>"
                + "<div style='padding:28px 32px;'>"
                + "<h2 style='color:#2d3748; font-size:18px; margin:0 0 12px;'>&#128075;&nbsp;&#161;Hola, " + nombre + "!</h2>"
                + "<p style='color:#4a5568; font-size:15px; line-height:1.7; margin:0 0 20px;'>Hemos recibido tu mensaje correctamente. Nuestro equipo lo revisar&aacute; y nos pondremos en contacto contigo a la brevedad posible.</p>"
                + "<div style='background:#f0fff4; border:1px solid #9ae6b4; border-radius:8px; padding:16px 20px; margin-bottom:28px;'>"
                + "<p style='color:#276749; font-weight:bold; font-size:14px; margin:0 0 4px;'>Tiempo de respuesta</p>"
                + "<p style='color:#4a5568; font-size:14px; margin:0;'>Normalmente respondemos en menos de 24 horas en d&iacute;as h&aacute;biles.</p>"
                + "</div>"
                + "<p style='color:#718096; font-size:14px; margin:0; text-align:center;'>Gracias por contactarnos. &#128591;</p>"
                + "</div>"
                + "<div style='background:#f7fafc; border-top:1px solid #e2e8f0; padding:16px 32px; text-align:center;'>"
                + "<p style='color:#a0aec0; font-size:12px; margin:0;'>La Poza &middot; Este correo fue generado autom&aacute;ticamente, por favor no respondas a este mensaje.</p>"
                + "</div>"
                + "</div>";

            helper.setText(contenido, true);
            mailSender.send(mail);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void enviarConfirmacionReserva(String correo, String nombre, String codigoReserva,
                                          String tipoReserva, String cancha,
                                          String fecha, String horario,
                                          String dni, String telefono,
                                          String implementos, String mes,
                                          String fechasClases) {
        try {
            MimeMessage mail = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mail, true);
            helper.setFrom("robinsonwelkinbiktuchumpi@gmail.com");
            helper.setTo(correo);
            helper.setSubject("✅ Reserva confirmada - La Poza | " + codigoReserva);

            String fechaHoy = LocalDate.now().toString();

            String contenido = "<div style='font-family:Arial,sans-serif; max-width:600px; margin:0 auto; background:#ffffff; border-radius:12px; overflow:hidden; border:1px solid #e2e8f0;'>"

                + "<div style='background:linear-gradient(135deg,#1a4731 0%,#276749 100%); padding:32px; text-align:center;'>"
                + "<div style='font-size:36px; margin-bottom:8px;'>⚽</div>"
                + "<h1 style='color:#ffffff; font-size:24px; margin:0; font-weight:900;'>¡Reserva Confirmada!</h1>"
                + "<p style='color:#9ae6b4; font-size:13px; margin:6px 0 0;'>La Poza — Confirmación automática</p>"
                + "</div>"

                + "<div style='padding:28px 32px;'>"
                + "<h2 style='color:#2d3748; font-size:18px; margin:0 0 12px;'>👋 ¡Hola, " + nombre + "!</h2>"
                + "<p style='color:#4a5568; font-size:15px; line-height:1.7; margin:0 0 20px;'>Tu reserva ha sido registrada exitosamente. Aquí tienes el resumen completo:</p>"

                + "<div style='background:#f0fff4; border:2px dashed #22c55e; border-radius:12px; padding:20px; text-align:center; margin-bottom:24px;'>"
                + "<p style='color:#276749; font-size:12px; font-weight:bold; margin:0 0 6px; text-transform:uppercase; letter-spacing:1px;'>Código de reserva</p>"
                + "<p style='color:#1a4731; font-size:30px; font-weight:900; letter-spacing:4px; margin:0;'>" + codigoReserva + "</p>"
                + "</div>"

                + "<div style='margin-bottom:20px;'>"
                + "<p style='color:#16a34a; font-size:11px; font-weight:800; text-transform:uppercase; letter-spacing:1.5px; margin:0 0 10px; padding-bottom:6px; border-bottom:2px solid #dcfce7;'>📋 Tipo de reserva</p>"
                + "<div style='display:flex; gap:8px; flex-wrap:wrap;'>"
                + "<span style='background:#ede9fe; color:#7c3aed; font-size:12px; font-weight:700; padding:5px 14px; border-radius:20px;'>" + tipoReserva + "</span>"
                + "<span style='background:#dcfce7; color:#15803d; font-size:12px; font-weight:700; padding:5px 14px; border-radius:20px;'>🏟️ " + cancha + "</span>"
                + "</div>"
                + "</div>"

                + "<div style='margin-bottom:20px;'>"
                + "<p style='color:#16a34a; font-size:11px; font-weight:800; text-transform:uppercase; letter-spacing:1.5px; margin:0 0 10px; padding-bottom:6px; border-bottom:2px solid #dcfce7;'>📅 Fecha y Horario</p>"
                + "<table style='width:100%; border-collapse:collapse; font-size:14px;'>"
                + (mes != null && !mes.isEmpty() ? "<tr style='border-bottom:1px solid #f3f4f6;'><td style='padding:10px 0; color:#6b7280;'>🗓️ Mes</td><td style='padding:10px 0; color:#111827; font-weight:700; text-align:right;'>" + mes + "</td></tr>" : "")
                + "<tr style='border-bottom:1px solid #f3f4f6;'>"
                + "<td style='padding:10px 0; color:#6b7280;'>📅 Fecha / Días</td>"
                + "<td style='padding:10px 0; color:#111827; font-weight:700; text-align:right;'>" + fecha + "</td>"
                + "</tr>"
                + "<tr>"
                + "<td style='padding:10px 0; color:#6b7280;'>⏰ Horario</td>"
                + "<td style='padding:10px 0; color:#111827; font-weight:700; text-align:right;'>" + horario + "</td>"
                + "</tr>"
                + "</table>"
                + (fechasClases != null && !fechasClases.isEmpty() ?
                    "<div style='background:#eff6ff; border:1px solid #bfdbfe; border-radius:10px; padding:14px; margin-top:12px;'>"
                    + "<p style='color:#1d4ed8; font-size:11px; font-weight:800; text-transform:uppercase; letter-spacing:1px; margin:0 0 10px;'>📅 Tus clases serán los días:</p>"
                    + "<div style='display:flex; flex-wrap:wrap; gap:6px;'>"
                    + Arrays.stream(fechasClases.split(","))
                        .map(f -> "<span style='background:#ffffff; border:1px solid #93c5fd; color:#1d4ed8; font-size:11px; font-weight:700; padding:4px 10px; border-radius:8px;'>" + f.trim() + "</span>")
                        .collect(java.util.stream.Collectors.joining())
                    + "</div>"
                    + "<p style='color:#60a5fa; font-size:10px; font-style:italic; margin:10px 0 0;'>* Este horario se repetirá durante todo el mes.</p>"
                    + "</div>"
                    : "")
                + "</div>"

                + "<div style='margin-bottom:20px;'>"
                + "<p style='color:#16a34a; font-size:11px; font-weight:800; text-transform:uppercase; letter-spacing:1.5px; margin:0 0 10px; padding-bottom:6px; border-bottom:2px solid #dcfce7;'>👤 Datos del responsable</p>"
                + "<table style='width:100%; border-collapse:collapse; font-size:14px;'>"
                + "<tr style='border-bottom:1px solid #f3f4f6;'><td style='padding:10px 0; color:#6b7280;'>Nombre</td><td style='padding:10px 0; color:#111827; font-weight:700; text-align:right;'>" + nombre + "</td></tr>"
                + (dni != null && !dni.isEmpty() ? "<tr style='border-bottom:1px solid #f3f4f6;'><td style='padding:10px 0; color:#6b7280;'>DNI</td><td style='padding:10px 0; color:#111827; font-weight:700; text-align:right;'>" + dni + "</td></tr>" : "")
                + (telefono != null && !telefono.isEmpty() ? "<tr style='border-bottom:1px solid #f3f4f6;'><td style='padding:10px 0; color:#6b7280;'>Teléfono</td><td style='padding:10px 0; color:#111827; font-weight:700; text-align:right;'>" + telefono + "</td></tr>" : "")
                + "<tr><td style='padding:10px 0; color:#6b7280;'>Correo</td><td style='padding:10px 0; color:#111827; font-weight:700; text-align:right;'>" + correo + "</td></tr>"
                + "</table>"
                + "</div>"

                + (implementos != null && !implementos.isEmpty() ?
                    "<div style='margin-bottom:20px;'>"
                    + "<p style='color:#16a34a; font-size:11px; font-weight:800; text-transform:uppercase; letter-spacing:1.5px; margin:0 0 10px; padding-bottom:6px; border-bottom:2px solid #dcfce7;'>🎽 Implementos solicitados</p>"
                    + "<div style='display:flex; flex-wrap:wrap; gap:6px;'>"
                    + Arrays.stream(implementos.split(","))
                        .map(i -> "<span style='background:#dcfce7; color:#15803d; font-size:12px; font-weight:700; padding:5px 14px; border-radius:20px;'>" + i.trim() + "</span>")
                        .collect(java.util.stream.Collectors.joining())
                    + "</div>"
                    + "</div>"
                    : "")

                + "<div style='background:#ebf8ff; border-left:4px solid #2b6cb0; border-radius:0 8px 8px 0; padding:14px 18px; margin-bottom:24px;'>"
                + "<p style='color:#2b6cb0; font-weight:bold; font-size:13px; margin:0 0 4px;'>⚠️ Importante</p>"
                + "<p style='color:#4a5568; font-size:13px; margin:0; line-height:1.6;'>Presenta tu código <strong>" + codigoReserva + "</strong> al momento de ingresar a la cancha.</p>"
                + "</div>"

                + "<p style='color:#718096; font-size:14px; margin:0; text-align:center;'>¡Nos vemos en la cancha! ⚽</p>"
                + "</div>"

                + "<div style='background:#f7fafc; border-top:1px solid #e2e8f0; padding:16px 32px; text-align:center;'>"
                + "<p style='color:#a0aec0; font-size:12px; margin:0;'>La Poza · Generado el " + fechaHoy + " · Este correo fue generado automáticamente</p>"
                + "</div>"
                + "</div>";

            helper.setText(contenido, true);
            mailSender.send(mail);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}