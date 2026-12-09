package com.wgt.imt.architecture.business.clients.validators;

import com.wgt.imt.architecture.business.clients.model.Client;
import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ClientMajeurValidatorStep")
class ClientMajeurValidatorStepTest {

    private ClientMajeurValidatorStep validator;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneId.of("Europe/Paris"));
        validator = new ClientMajeurValidatorStep(clock);
    }

    private Client nele(final LocalDate birthdate) {
        return Client.builder().birthdate(birthdate).build();
    }

    @Test
    @DisplayName("Devrait valider un client adulte")
    void shouldValidateAdultClient() {
        assertDoesNotThrow(() -> validator.check(nele(LocalDate.of(1990, 5, 12))));
    }

    @Test
    @DisplayName("Devrait valider un client qui a 18 ans aujourd'hui")
    void shouldValidateClientTurning18Today() {
        assertDoesNotThrow(() -> validator.check(nele(LocalDate.of(2008, 12, 9))));
    }

    @Test
    @DisplayName("Devrait lever ConstraintValidationException si le client aura 18 ans demain")
    void shouldThrowConstraintWhenClientTurns18Tomorrow() {
        assertThrows(ConstraintValidationException.class, () -> validator.check(nele(LocalDate.of(2008, 12, 10))));
    }
}
