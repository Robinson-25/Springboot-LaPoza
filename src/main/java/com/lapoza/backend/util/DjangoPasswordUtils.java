package com.lapoza.backend.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.spec.KeySpec;
import java.util.Base64;

public class DjangoPasswordUtils {

    public static boolean verificar(String passwordIngresada, String hashDjango) {
        try {
            // Formato Django: pbkdf2_sha256$iterations$salt$hash
            String[] partes = hashDjango.split("\\$");
            if (partes.length != 4) return false;

            int iterations = Integer.parseInt(partes[1]);
            String salt = partes[2];
            String hashGuardado = partes[3];

            // Generar hash con los mismos parámetros
            KeySpec spec = new PBEKeySpec(
                passwordIngresada.toCharArray(),
                salt.getBytes(),
                iterations,
                256
            );
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hashGenerado = factory.generateSecret(spec).getEncoded();

            String hashGeneradoBase64 = Base64.getEncoder().encodeToString(hashGenerado);

            return hashGeneradoBase64.equals(hashGuardado);

        } catch (Exception e) {
            return false;
        }
    }
}