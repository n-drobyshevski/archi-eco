package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.clients.ClientsBddService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContratClientExistValidatorStep")
class ContratClientExistValidatorStepTest {

    @Mock
    private ClientsBddService clientsBddService;

    private ContratClientExistValidatorStep validator;
    private Contrat contrat;

    @BeforeEach
    void setUp() {
        validator = new ContratClientExistValidatorStep(clientsBddService);
        contrat = Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 8))
                .build();
    }

    @Test
    @DisplayName("Devrait accepter un contrat dont le client existe")
    void shouldAcceptWhenClientExists() {
        // Given
        when(clientsBddService.exist(contrat.getClientIdentifier())).thenReturn(true);

        // When & Then
        assertDoesNotThrow(() -> validator.check(contrat));
    }

    @Test
    @DisplayName("Devrait lever NotFoundValidationException si le client n'existe pas")
    void shouldThrowNotFoundWhenClientDoesNotExist() {
        // Given
        when(clientsBddService.exist(contrat.getClientIdentifier())).thenReturn(false);

        // When & Then
        NotFoundValidationException exception = assertThrows(
                NotFoundValidationException.class,
                () -> validator.check(contrat)
        );
        assertTrue(exception.getMessage().contains(contrat.getClientIdentifier().toString()));
    }
}