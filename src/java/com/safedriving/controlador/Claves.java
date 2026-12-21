package com.safedriving.controlador;

import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Claves {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Claves() {
    }

    public static String generarHash(String clave) throws GeneralSecurityException {
        byte[] sal = new byte[16];
        ALEATORIO.nextBytes(sal);

        char[] caracteres = clave.toCharArray();
        PBEKeySpec especificacion = new PBEKeySpec(caracteres, sal, 600_000, 256);

        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacion).getEncoded();

            HexFormat hex = HexFormat.of();
            return hex.formatHex(sal) + ":" + hex.formatHex(hash);
        } finally {
            especificacion.clearPassword();
            Arrays.fill(caracteres, '\0');
        }
    }
}