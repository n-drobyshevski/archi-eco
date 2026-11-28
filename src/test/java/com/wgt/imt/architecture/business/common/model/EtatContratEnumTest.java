package com.wgt.imt.architecture.business.common.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EtatContratEnum")
class EtatContratEnumTest {

    @Nested
    @DisplayName("from(String)")
    class From {

        @ParameterizedTest
        @EnumSource(EtatContratEnum.class)
        @DisplayName("Devrait retourner l'état correspondant à son nom")
        void shouldReturnEtatForItsName(final EtatContratEnum etat) {
            // When
            Optional<EtatContratEnum> result = EtatContratEnum.from(etat.name());

            // Then
            assertTrue(result.isPresent());
            assertEquals(etat, result.get());
        }

        @Test
        @DisplayName("Devrait retourner Optional.empty pour une valeur null")
        void shouldReturnEmptyOptionalForNull() {
            assertFalse(EtatContratEnum.from(null).isPresent());
        }

        @Test
        @DisplayName("Devrait retourner Optional.empty pour une valeur invalide")
        void shouldReturnEmptyOptionalForInvalidValue() {
            assertEquals(Optional.empty(), EtatContratEnum.from("PERDU"));
        }
    }

    @Nested
    @DisplayName("fromOrDefault(String)")
    class FromOrDefault {

        @Test
        @DisplayName("Devrait retourner EN_RETARD pour 'EN_RETARD'")
        void shouldReturnEnRetardForEnRetardString() {
            assertEquals(EtatContratEnum.EN_RETARD, EtatContratEnum.fromOrDefault("EN_RETARD"));
        }

        @Test
        @DisplayName("Devrait retourner INCONNU pour une valeur null")
        void shouldReturnInconnuForNull() {
            assertEquals(EtatContratEnum.INCONNU, EtatContratEnum.fromOrDefault(null));
        }

        @Test
        @DisplayName("Devrait retourner INCONNU pour une valeur invalide")
        void shouldReturnInconnuForInvalidValue() {
            assertEquals(EtatContratEnum.INCONNU, EtatContratEnum.fromOrDefault("PERDU"));
        }
    }

    @Nested
    @DisplayName("ACCEPTABLE_VALUES")
    class AcceptableValues {

        @Test
        @DisplayName("Devrait contenir les valeurs acceptables sans INCONNU")
        void shouldContainAcceptableValues() {
            assertTrue(EtatContratEnum.ACCEPTABLE_VALUES.contains("EN_ATTENTE"));
            assertTrue(EtatContratEnum.ACCEPTABLE_VALUES.contains("EN_COURS"));
            assertTrue(EtatContratEnum.ACCEPTABLE_VALUES.contains("TERMINE"));
            assertTrue(EtatContratEnum.ACCEPTABLE_VALUES.contains("EN_RETARD"));
            assertTrue(EtatContratEnum.ACCEPTABLE_VALUES.contains("ANNULE"));
            assertFalse(EtatContratEnum.ACCEPTABLE_VALUES.contains("INCONNU"));
        }
    }

    @Nested
    @DisplayName("peutPasserA(EtatContratEnum)")
    class PeutPasserA {

        @Test
        @DisplayName("Devrait autoriser les transitions du cycle de vie")
        void shouldAllowLifecycleTransitions() {
            assertTrue(EtatContratEnum.EN_ATTENTE.peutPasserA(EtatContratEnum.EN_COURS));
            assertTrue(EtatContratEnum.EN_ATTENTE.peutPasserA(EtatContratEnum.ANNULE));
            assertTrue(EtatContratEnum.EN_COURS.peutPasserA(EtatContratEnum.TERMINE));
            assertTrue(EtatContratEnum.EN_COURS.peutPasserA(EtatContratEnum.EN_RETARD));
            assertTrue(EtatContratEnum.EN_RETARD.peutPasserA(EtatContratEnum.TERMINE));
        }

        @Test
        @DisplayName("Devrait refuser de sortir d'un état final")
        void shouldRefuseLeavingFinalState() {
            assertFalse(EtatContratEnum.TERMINE.peutPasserA(EtatContratEnum.EN_COURS));
            assertFalse(EtatContratEnum.ANNULE.peutPasserA(EtatContratEnum.EN_COURS));
        }

        @Test
        @DisplayName("Devrait refuser les sauts d'étape")
        void shouldRefuseSkippingSteps() {
            assertFalse(EtatContratEnum.EN_ATTENTE.peutPasserA(EtatContratEnum.TERMINE));
            assertFalse(EtatContratEnum.EN_RETARD.peutPasserA(EtatContratEnum.EN_COURS));
        }
    }
}
