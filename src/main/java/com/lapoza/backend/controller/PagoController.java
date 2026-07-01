package com.lapoza.backend.controller;

import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.payment.PaymentCreateRequest;
import com.mercadopago.client.payment.PaymentPayerRequest;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.payment.Payment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@RestController
@RequestMapping("/pagos")
@CrossOrigin(origins = "*")
public class PagoController {

    private static final String ACCESS_TOKEN =
        "APP_USR-7878876552799421-051508-7e02fc103cbf2475a32c9147287ba859-2982312733";

    // =============================================
    // PAGO CON TARJETA
    // =============================================
    @PostMapping("/procesar")
    public ResponseEntity<?> procesarPago(@RequestBody Map<String, Object> body) {
        try {
            MercadoPagoConfig.setAccessToken(ACCESS_TOKEN);

            String token      = (String) body.get("token");
            int cuotas        = body.get("installments") != null
                                ? Integer.parseInt(body.get("installments").toString()) : 1;

            // ✅ CORRECCIÓN: fallback 0.0 en vez de 1.0
            double monto      = body.get("monto") != null
                                ? Double.parseDouble(body.get("monto").toString()) : 0.0;
            String metodoPago = (String) body.get("payment_method_id");

            // ✅ CORRECCIÓN: validar monto mínimo antes de llamar a MercadoPago
            if (monto < 1.5) {
                System.out.println("=== ERROR: Monto inválido: " + monto + " ===");
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Monto inválido: S/ " + monto + ". El mínimo es S/ 1.50"
                ));
            }

            String correo = "pagador@lapoza.com";
            String dniNum = "00000000";
            if (body.get("payer") instanceof Map<?, ?> payerRaw) {
                correo = payerRaw.get("email") != null ? payerRaw.get("email").toString() : correo;
                if (payerRaw.get("identification") instanceof Map<?, ?> identRaw) {
                    dniNum = identRaw.get("number") != null
                             ? identRaw.get("number").toString() : dniNum;
                }
            }

            System.out.println("=== PROCESANDO PAGO ===");
            System.out.println("Token: " + token);
            System.out.println("Monto: " + monto);
            System.out.println("Método: " + metodoPago);
            System.out.println("Correo: " + correo);
            System.out.println("DNI: " + dniNum);
            System.out.println("Cuotas: " + cuotas);

            PaymentCreateRequest request = PaymentCreateRequest.builder()
                // ✅ CORRECCIÓN: String.valueOf evita imprecisión de punto flotante
                .transactionAmount(new BigDecimal(String.valueOf(monto)).setScale(2, RoundingMode.HALF_UP))
                .token(token)
                .description("Reserva La Poza")
                .installments(cuotas)
                .paymentMethodId(metodoPago)
                .payer(PaymentPayerRequest.builder()
                    .email(correo)
                    .build())
                .build();

            PaymentClient client = new PaymentClient();
            Payment payment = client.create(request);

            System.out.println("=== PAGO RESULTADO ===");
            System.out.println("Status: " + payment.getStatus());
            System.out.println("Status detail: " + payment.getStatusDetail());
            System.out.println("ID: " + payment.getId());

            if ("approved".equals(payment.getStatus())) {
                // Guardar en Django automáticamente
                try {
                    String codigoReserva = body.get("codigo_reserva") != null 
                        ? body.get("codigo_reserva").toString() : null;
                    double montoFinal = monto;
                    Long mpId = payment.getId();

                    if (codigoReserva != null) {
                        java.net.http.HttpClient httpClient = java.net.http.HttpClient.newHttpClient();
                        String jsonBody = String.format(
                            "{\"codigo_reserva\":\"%s\",\"monto\":%.2f,\"metodo_pago\":\"TRANSFERENCIA\",\"estado\":\"PAGADO\",\"codigo_operacion\":\"%s\"}",
                            codigoReserva, montoFinal, mpId
                        );
                        java.net.http.HttpRequest httpRequest = java.net.http.HttpRequest.newBuilder()
                            .uri(java.net.URI.create("http://127.0.0.1:8000/api/pagos/guardar-mp/"))
                            .header("Content-Type", "application/json")
                            .POST(java.net.http.HttpRequest.BodyPublishers.ofString(jsonBody))
                            .build();
                        httpClient.send(httpRequest, java.net.http.HttpResponse.BodyHandlers.ofString());
                    }
                } catch (Exception ex) {
                    System.err.println("Error guardando pago en Django: " + ex.getMessage());
                }
            }

            return ResponseEntity.ok(Map.of(
                "status", payment.getStatus(),
                "status_detail", payment.getStatusDetail() != null ? payment.getStatusDetail() : "",
                "id", payment.getId()
            ));

        } catch (MPApiException e) {
            e.printStackTrace();
            System.out.println("=== MP API ERROR ===");
            System.out.println("Status code: " + e.getStatusCode());
            System.out.println("MP Error detalle: " + (e.getApiResponse() != null ? e.getApiResponse().getContent() : "sin detalle"));
            return ResponseEntity.status(500).body(Map.of(
                "error",  e.getMessage(),
                "detail", e.getApiResponse() != null ? e.getApiResponse().getContent() : ""
            ));
        } catch (MPException e) {
            e.printStackTrace();
            System.out.println("=== MP ERROR ===");
            System.out.println("Error: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("=== ERROR GENERAL ===");
            System.out.println("Error: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // =============================================
    // PAGO CON YAPE
    // =============================================
    @PostMapping("/yape")
    public ResponseEntity<?> procesarYape(@RequestBody Map<String, Object> body) {
        try {
            MercadoPagoConfig.setAccessToken(ACCESS_TOKEN);

            // ✅ CORRECCIÓN: fallback 0.0 y validación de monto mínimo
            double monto = body.get("monto") != null
                           ? Double.parseDouble(body.get("monto").toString()) : 0.0;

            if (monto < 1.5) {
                System.out.println("=== ERROR YAPE: Monto inválido: " + monto + " ===");
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Monto inválido: S/ " + monto + ". El mínimo es S/ 1.50"
                ));
            }

            String otp         = body.get("otp") != null ? body.get("otp").toString() : "";
            String phoneNumber = body.get("phoneNumber") != null
                                 ? body.get("phoneNumber").toString() : "";

            String correo = "pagador@lapoza.com";
            String dniNum = "00000000";
            if (body.get("payer") instanceof Map<?, ?> payerRaw) {
                correo = payerRaw.get("email") != null ? payerRaw.get("email").toString() : correo;
                if (payerRaw.get("identification") instanceof Map<?, ?> identRaw) {
                    dniNum = identRaw.get("number") != null
                             ? identRaw.get("number").toString() : dniNum;
                }
            }

            System.out.println("=== PROCESANDO PAGO YAPE ===");
            System.out.println("Monto: " + monto);
            System.out.println("Phone: " + phoneNumber);
            System.out.println("Correo: " + correo);

            PaymentCreateRequest request = PaymentCreateRequest.builder()
                // ✅ CORRECCIÓN: String.valueOf evita imprecisión de punto flotante
                .transactionAmount(new BigDecimal(String.valueOf(monto)).setScale(2, RoundingMode.HALF_UP))
                .paymentMethodId("yape")
                .description("Reserva La Poza - Yape")
                .payer(PaymentPayerRequest.builder()
                    .email(correo)
                    .build())
                .metadata(Map.of(
                    "phone_number", phoneNumber,
                    "otp",          otp
                ))
                .build();

            PaymentClient client = new PaymentClient();
            Payment payment = client.create(request);

            System.out.println("=== YAPE RESULTADO ===");
            System.out.println("Status: " + payment.getStatus());
            System.out.println("Status detail: " + payment.getStatusDetail());

            if ("approved".equals(payment.getStatus())) {
                // Guardar en Django automáticamente
                try {
                    String codigoReserva = body.get("codigo_reserva") != null 
                        ? body.get("codigo_reserva").toString() : null;
                    double montoFinal = monto;
                    Long mpId = payment.getId();

                    if (codigoReserva != null) {
                        java.net.http.HttpClient httpClient = java.net.http.HttpClient.newHttpClient();
                        String jsonBody = String.format(
                            "{\"codigo_reserva\":\"%s\",\"monto\":%.2f,\"metodo_pago\":\"TRANSFERENCIA\",\"estado\":\"PAGADO\",\"codigo_operacion\":\"%s\"}",
                            codigoReserva, montoFinal, mpId
                        );
                        java.net.http.HttpRequest httpRequest = java.net.http.HttpRequest.newBuilder()
                            .uri(java.net.URI.create("http://127.0.0.1:8000/api/pagos/guardar-mp/"))
                            .header("Content-Type", "application/json")
                            .POST(java.net.http.HttpRequest.BodyPublishers.ofString(jsonBody))
                            .build();
                        httpClient.send(httpRequest, java.net.http.HttpResponse.BodyHandlers.ofString());
                    }
                } catch (Exception ex) {
                    System.err.println("Error guardando pago en Django: " + ex.getMessage());
                }
            }

            return ResponseEntity.ok(Map.of(
                "status", payment.getStatus(),
                "status_detail", payment.getStatusDetail() != null ? payment.getStatusDetail() : "",
                "id", payment.getId()
            ));

        } catch (MPApiException e) {
            e.printStackTrace();
            System.out.println("=== YAPE MP API ERROR ===");
            System.out.println("Status code: " + e.getStatusCode());
            System.out.println("MP Error detalle: " + (e.getApiResponse() != null ? e.getApiResponse().getContent() : "sin detalle"));
            return ResponseEntity.status(500).body(Map.of(
                "error",  e.getMessage(),
                "detail", e.getApiResponse() != null ? e.getApiResponse().getContent() : ""
            ));
        } catch (MPException e) {
            e.printStackTrace();
            System.out.println("=== YAPE MP ERROR ===");
            System.out.println("Error: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("=== YAPE ERROR GENERAL ===");
            System.out.println("Error: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
        
    }
    
    
}