package com.wgt.imt.architecture.business.common.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DateImtUtils")
class DateImtUtilsTest {

    @Nested
    @DisplayName("parseOrNull(String)")
    class ParseOrNull {

        @Test
        @DisplayName("Devrait convertir une date au format ISO")
        void shouldParseIsoDate() {
            assertEquals(LocalDate.of(2026, 12, 15), DateImtUtils.parseOrNull("2026-12-15"));
        }

        @Test
        @DisplayName("Devrait retourner null pour une valeur null")
        void shouldReturnNullForNull() {
            assertNull(DateImtUtils.parseOrNull(null));
        }

        @Test
        @DisplayName("Devrait retourner null pour une date mal formée")
        void shouldReturnNullForMalformedDate() {
            assertNull(DateImtUtils.parseOrNull("15/12/2026"));
        }

        @Test
        @DisplayName("Devrait retourner null pour une date inexistante")
        void shouldReturnNullForImpossibleDate() {
            assertNull(DateImtUtils.parseOrNull("2026-02-30"));
        }
    }

    @Nested
    @DisplayName("formatOrNull(LocalDate)")
    class FormatOrNull {

        @Test
        @DisplayName("Devrait formater une date au format ISO")
        void shouldFormatIsoDate() {
            assertEquals("2026-12-15", DateImtUtils.formatOrNull(LocalDate.of(2026, 12, 15)));
        }

        @Test
        @DisplayName("Devrait retourner null pour une date null")
        void shouldReturnNullForNull() {
            assertNull(DateImtUtils.formatOrNull(null));
        }
    }
}
