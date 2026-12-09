package com.wgt.imt.architecture.business.clients.validators;

import com.wgt.imt.architecture.business.clients.model.Client;
import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.infrastructures.bdd.clients.ClientsBddService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClientLicenseAlreadyUsedValidatorStep")
class ClientLicenseAlreadyUsedValidatorStepTest {

    @Mock
    private ClientsBddService clientsBddService;

    private ClientLicenseAlreadyUsedValidatorStep validator;

    @BeforeEach
    void setUp() {
        validator = new ClientLicenseAlreadyUsedValidatorStep(clientsBddService);
    }

    @Test
    @DisplayName("Devrait valider un numéro de permis encore inutilisé")
    void shouldValidateUnusedLicense() {
        Client existant = Client.builder().licenseNumber("120575100123").build();
        Client nouveau = Client.builder().licenseNumber("990575100999").build();
        when(clientsBddService.getAll()).thenReturn(List.of(existant));

        assertDoesNotThrow(() -> validator.check(nouveau));
    }

    @Test
    @DisplayName("Devrait lever ConflictValidationException si un autre client a le même permis")
    void shouldThrowConflictWhenLicenseUsedByAnotherClient() {
        Client existant = Client.builder().licenseNumber("120575100123").build();
        Client nouveau = Client.builder().licenseNumber("120575100123").build();
        when(clientsBddService.getAll()).thenReturn(List.of(existant));

        ConflictValidationException exception = assertThrows(ConflictValidationException.class, () -> validator.check(nouveau));

        assertTrue(exception.getMessage().contains("120575100123"));
    }

    @Test
    @DisplayName("Devrait ignorer le client lui-même")
    void shouldIgnoreTheClientItself() {
        Client client = Client.builder().licenseNumber("120575100123").build();
        when(clientsBddService.getAll()).thenReturn(List.of(client));

        assertDoesNotThrow(() -> validator.check(client));
    }
}
