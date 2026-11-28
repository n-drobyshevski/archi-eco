package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.configurations.ClockConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ContratDatesValidatorStep")
class ContratDatesValidatorStepTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ClockConfiguration.ZONE);
    private final ContratDatesValidatorStep validator = new ContratDatesValidatorStep(clock);

    private Contrat contrat(final LocalDate startDate, final LocalDate endDate) {
        return Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(startDate)
                .endDate(endDate)
                .build();
    }

    @Test
    @DisplayName("Devrait accepter un contrat qui commence aujourd'hui")
    void shouldAcceptContratStartingToday() {
        assertDoesNotThrow(() -> validator.check(contrat(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 8))));
    }

    @Test
    @DisplayName("Devrait accepter une location d'un seul jour")
    void shouldAcceptOneDayRental() {
        assertDoesNotThrow(() -> validator.check(contrat(LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 5))));
    }

    @Test
    @DisplayName("Devrait refuser un contrat qui commence dans le passé")
    void shouldRejectContratStartingInThePast() {
        assertThrows(ConstraintValidationException.class,
                () -> validator.check(contrat(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 8))));
    }

    @Test
    @DisplayName("Devrait refuser une date de fin avant la date de début")
    void shouldRejectEndDateBeforeStartDate() {
        assertThrows(ConstraintValidationException.class,
                () -> validator.check(contrat(LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 5))));
    }
}