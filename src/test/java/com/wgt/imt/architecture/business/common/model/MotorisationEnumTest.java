package com.wgt.imt.architecture.business.common.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MotorisationEnum")
class MotorisationEnumTest {

    @Nested
    @DisplayName("from(String)")
    class From {

        @ParameterizedTest
        @EnumSource(MotorisationEnum.class)
        @DisplayName("Devrait retourner la motorisation correspondant à son nom")
        void shouldReturnMotorisationForItsName(final MotorisationEnum motorisation) {
            // When
            Optional<MotorisationEnum> result = MotorisationEnum.from(motorisation.name());

            // Then
            assertTrue(result.isPresent());
            assertEquals(motorisation, result.get());
        }

        @Test
        @DisplayName("Devrait retourner Optional.empty pour une valeur null")
        void shouldReturnEmptyOptionalForNull() {
            assertFalse(MotorisationEnum.from(null).isPresent());
        }

        @Test
        @DisplayName("Devrait retourner Optional.empty pour une valeur invalide")
        void shouldReturnEmptyOptionalForInvalidValue() {
            assertEquals(Optional.empty(), MotorisationEnum.from("VAPEUR"));
        }
    }

    @Nested
    @DisplayName("fromOrDefault(String)")
    class FromOrDefault {

        @Test
        @DisplayName("Devrait retourner ELECTRIQUE pour 'ELECTRIQUE'")
        void shouldReturnElectriqueForElectriqueString() {
            assertEquals(MotorisationEnum.ELECTRIQUE, MotorisationEnum.fromOrDefault("ELECTRIQUE"));
        }

        @Test
        @DisplayName("Devrait retourner INCONNU pour une valeur null")
        void shouldReturnInconnuForNull() {
            assertEquals(MotorisationEnum.INCONNU, MotorisationEnum.fromOrDefault(null));
        }

        @Test
        @DisplayName("Devrait retourner INCONNU pour une valeur invalide")
        void shouldReturnInconnuForInvalidValue() {
            assertEquals(MotorisationEnum.INCONNU, MotorisationEnum.fromOrDefault("VAPEUR"));
        }
    }

    @Nested
    @DisplayName("ACCEPTABLE_VALUES")
    class AcceptableValues {

        @Test
        @DisplayName("Devrait contenir les valeurs acceptables sans INCONNU")
        void shouldContainAcceptableValues() {
            assertTrue(MotorisationEnum.ACCEPTABLE_VALUES.contains("ESSENCE"));
            assertTrue(MotorisationEnum.ACCEPTABLE_VALUES.contains("DIESEL"));
            assertTrue(MotorisationEnum.ACCEPTABLE_VALUES.contains("HYBRIDE"));
            assertTrue(MotorisationEnum.ACCEPTABLE_VALUES.contains("ELECTRIQUE"));
            assertFalse(MotorisationEnum.ACCEPTABLE_VALUES.contains("INCONNU"));
        }
    }
}
