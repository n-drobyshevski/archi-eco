package com.wgt.imt.architecture.business.contrats;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.validators.ContratTransitionEtatValidatorStep;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContratTransitionEtatValidatorStep")
class ContratTransitionEtatValidatorStepTest {

    @Mock
    private ContratsBddService contratsBddService;

    private ContratTransitionEtatValidatorStep validator;
    private Contrat enBase;

    @BeforeEach
    void setUp() {
        validator = new ContratTransitionEtatValidatorStep(contratsBddService);
        enBase = Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 8))
                .etat(EtatContratEnum.EN_ATTENTE)
                .build();
    }

    @Test
    @DisplayName("Devrait accepter une transition autorisée")
    void shouldAcceptAllowedTransition() {
        // Given
        Contrat demande = enBase.toBuilder().etat(EtatContratEnum.EN_COURS).build();
        when(contratsBddService.get(enBase.getIdentifier())).thenReturn(Optional.of(enBase));

        // When & Then
        assertDoesNotThrow(() -> validator.check(demande));
    }

    @Test
    @DisplayName("Devrait refuser de sortir d'un état final")
    void shouldRejectTransitionFromFinalState() {
        // Given
        Contrat termine = enBase.toBuilder().etat(EtatContratEnum.TERMINE).build();
        Contrat demande = termine.toBuilder().etat(EtatContratEnum.EN_COURS).build();
        when(contratsBddService.get(termine.getIdentifier())).thenReturn(Optional.of(termine));

        // When & Then
        ConflictValidationException exception = assertThrows(
                ConflictValidationException.class,
                () -> validator.check(demande)
        );
        assertTrue(exception.getMessage().contains("TERMINE"));
        assertTrue(exception.getMessage().contains("EN_COURS"));
    }

    @Test
    @DisplayName("Devrait refuser un saut d'étape")
    void shouldRejectSkippingStep() {
        // Given
        Contrat demande = enBase.toBuilder().etat(EtatContratEnum.TERMINE).build();
        when(contratsBddService.get(enBase.getIdentifier())).thenReturn(Optional.of(enBase));

        // When & Then
        assertThrows(ConflictValidationException.class, () -> validator.check(demande));
    }

    @Test
    @DisplayName("Devrait lever NotFoundValidationException si le contrat n'existe pas")
    void shouldThrowNotFoundWhenContratDoesNotExist() {
        // Given
        Contrat demande = enBase.toBuilder().etat(EtatContratEnum.EN_COURS).build();
        when(contratsBddService.get(enBase.getIdentifier())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NotFoundValidationException.class, () -> validator.check(demande));
    }
}