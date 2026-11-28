package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.configurations.ClockConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ContratDebutAtteintValidatorStep")
class ContratDebutAtteintValidatorStepTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ClockConfiguration.ZONE);
    private final ContratDebutAtteintValidatorStep validator = new ContratDebutAtteintValidatorStep(clock);

    private Contrat contratCommencant(final LocalDate startDate) {
        return Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(startDate)
                .endDate(startDate.plusDays(5))
                .build();
    }

    @Test
    @DisplayName("Devrait accepter un contrat qui commence aujourd'hui")
    void shouldAcceptContratStartingToday() {
        assertDoesNotThrow(() -> validator.check(contratCommencant(LocalDate.of(2026, 12, 5))));
    }

    @Test
    @DisplayName("Devrait accepter un contrat dont la date de début est passée")
    void shouldAcceptContratWithPastStartDate() {
        assertDoesNotThrow(() -> validator.check(contratCommencant(LocalDate.of(2026, 12, 3))));
    }

    @Test
    @DisplayName("Devrait refuser un contrat qui commence demain")
    void shouldRejectContratStartingTomorrow() {
        assertThrows(ConflictValidationException.class,
                () -> validator.check(contratCommencant(LocalDate.of(2026, 12, 6))));
    }
}
