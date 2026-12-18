package com.bossrush;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bossrush.core.NameValidator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

class NameValidatorTest {
    @ParameterizedTest
    @ValueSource(strings = {"Ember", "Pri 12", "Añil", "abc", "Abcdefghij12"})
    void acceptsValidNames(String name) {
        assertTrue(NameValidator.isValid(name), name);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ab", "Abcdefghijk12", " Ember", "Ember ", "Em;ber", "../x", "a\"b c", "<script>"})
    void rejectsInvalidNames(String name) {
        assertFalse(NameValidator.isValid(name), name);
    }

    @Test
    void reportsHelpfulMessages() {
        assertEquals("Minimo 3 caracteres", NameValidator.error("ab").orElseThrow());
        assertEquals("Maximo 12 caracteres", NameValidator.error("abcdefghijklm").orElseThrow());
        assertEquals("Escribe un nombre", NameValidator.error(null).orElseThrow());
    }
}
