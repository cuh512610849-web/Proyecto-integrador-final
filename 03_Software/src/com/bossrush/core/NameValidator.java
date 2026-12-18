package com.bossrush.core;

import java.util.Optional;
import java.util.regex.Pattern;

/** Valida el nombre del jugador (RF-02, RNF-07): 3 a 12 caracteres alfanuméricos o espacios internos. */
public final class NameValidator {
    private static final Pattern VALID = Pattern.compile("^[A-Za-zÁÉÍÓÚÑáéíóúñ0-9][A-Za-zÁÉÍÓÚÑáéíóúñ0-9 ]{1,10}[A-Za-zÁÉÍÓÚÑáéíóúñ0-9]$");

    private NameValidator() { }

    /** Devuelve el mensaje de error o vacío si el nombre es válido. */
    public static Optional<String> error(String name) {
        if (name == null || name.isEmpty()) {
            return Optional.of("Escribe un nombre");
        }
        if (name.length() < 3) {
            return Optional.of("Minimo 3 caracteres");
        }
        if (name.length() > 12) {
            return Optional.of("Maximo 12 caracteres");
        }
        if (!VALID.matcher(name).matches()) {
            return Optional.of("Solo letras, numeros y espacios");
        }
        return Optional.empty();
    }

    public static boolean isValid(String name) {
        return error(name).isEmpty();
    }
}
