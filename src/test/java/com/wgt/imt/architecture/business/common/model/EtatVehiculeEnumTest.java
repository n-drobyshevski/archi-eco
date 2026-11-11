package com.wgt.imt.architecture.business.common.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EtatVehiculeEnum")
class EtatVehiculeEnumTest {

    @Nested
    @DisplayName("from(String)")
    class From {

        @ParameterizedTest
        @EnumSource(EtatVehiculeEnum.class)
        @DisplayName("Devrait retourner l'état correspondant à son nom")
        void shouldReturnEtatForItsName(final EtatVehiculeEnum etat) {
            // When
            Optional<EtatVehiculeEnum> result = EtatVehiculeEnum.from(etat.name());

            // Then
            assertTrue(result.isPresent());
            assertEquals(etat, result.get());
        }

        @Test
        @DisplayName("Devrait retourner Optional.empty pour une valeur null")
        void shouldReturnEmptyOptionalForNull() {
            assertFalse(EtatVehiculeEnum.from(null).isPresent());
        }

        @Test
        @DisplayName("Devrait retourner Optional.empty pour une valeur invalide")
        void shouldReturnEmptyOptionalForInvalidValue() {
            assertEquals(Optional.empty(), EtatVehiculeEnum.from("CASSE"));
        }
    }

    @Nested
    @DisplayName("fromOrDefault(String)")
    class FromOrDefault {

        @Test
        @DisplayName("Devrait retourner EN_PANNE pour 'EN_PANNE'")
        void shouldReturnEnPanneForEnPanneString() {
            assertEquals(EtatVehiculeEnum.EN_PANNE, EtatVehiculeEnum.fromOrDefault("EN_PANNE"));
        }

        @Test
        @DisplayName("Devrait retourner INCONNU pour une valeur null")
        void shouldReturnInconnuForNull() {
            assertEquals(EtatVehiculeEnum.INCONNU, EtatVehiculeEnum.fromOrDefault(null));
        }

        @Test
        @DisplayName("Devrait retourner INCONNU pour une valeur invalide")
        void shouldReturnInconnuForInvalidValue() {
            assertEquals(EtatVehiculeEnum.INCONNU, EtatVehiculeEnum.fromOrDefault("CASSE"));
        }
    }

    @Nested
    @DisplayName("ACCEPTABLE_VALUES")
    class AcceptableValues {

        @Test
        @DisplayName("Devrait contenir les valeurs acceptables sans INCONNU")
        void shouldContainAcceptableValues() {
            assertTrue(EtatVehiculeEnum.ACCEPTABLE_VALUES.contains("DISPONIBLE"));
            assertTrue(EtatVehiculeEnum.ACCEPTABLE_VALUES.contains("EN_LOCATION"));
            assertTrue(EtatVehiculeEnum.ACCEPTABLE_VALUES.contains("EN_PANNE"));
            assertFalse(EtatVehiculeEnum.ACCEPTABLE_VALUES.contains("INCONNU"));
        }
    }
}
