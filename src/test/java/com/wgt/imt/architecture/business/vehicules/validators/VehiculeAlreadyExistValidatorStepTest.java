package com.wgt.imt.architecture.business.vehicules.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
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
@DisplayName("VehiculeAlreadyExistValidatorStep")
class VehiculeAlreadyExistValidatorStepTest {

    @Mock
    private VehiculesBddService vehiculesBddService;

    private VehiculeAlreadyExistValidatorStep validator;

    @BeforeEach
    void setUp() {
        validator = new VehiculeAlreadyExistValidatorStep(vehiculesBddService);
    }

    @Test
    @DisplayName("Devrait valider un véhicule dont l'immatriculation est libre")
    void shouldValidateVehiculeWithFreeRegistration() {
        Vehicule existant = Vehicule.builder().registration("AB-123-CD").build();
        Vehicule nouveau = Vehicule.builder().registration("EF-456-GH").build();
        when(vehiculesBddService.getAll()).thenReturn(List.of(existant));

        assertDoesNotThrow(() -> validator.check(nouveau));
    }

    @Test
    @DisplayName("Devrait lever ConflictValidationException si l'immatriculation existe déjà")
    void shouldThrowConflictWhenRegistrationAlreadyExists() {
        Vehicule existant = Vehicule.builder().registration("AB-123-CD").build();
        Vehicule nouveau = Vehicule.builder().registration("AB-123-CD").build();
        when(vehiculesBddService.getAll()).thenReturn(List.of(existant));

        ConflictValidationException exception = assertThrows(ConflictValidationException.class, () -> validator.check(nouveau));

        assertTrue(exception.getMessage().contains("AB-123-CD"));
    }
}
