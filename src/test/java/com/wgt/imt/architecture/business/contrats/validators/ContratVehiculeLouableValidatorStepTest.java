package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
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
@DisplayName("ContratVehiculeLouableValidatorStep")
class ContratVehiculeLouableValidatorStepTest {

    @Mock
    private VehiculesBddService vehiculesBddService;

    private ContratVehiculeLouableValidatorStep validator;
    private Contrat contrat;

    @BeforeEach
    void setUp() {
        validator = new ContratVehiculeLouableValidatorStep(vehiculesBddService);
        contrat = Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 8))
                .build();
    }

    private void vehiculeEnEtat(final EtatVehiculeEnum etat) {
        when(vehiculesBddService.get(contrat.getVehiculeIdentifier()))
                .thenReturn(Optional.of(Vehicule.builder().etat(etat).build()));
    }

    @Test
    @DisplayName("Devrait accepter un véhicule disponible")
    void shouldAcceptAvailableVehicule() {
        vehiculeEnEtat(EtatVehiculeEnum.DISPONIBLE);
        assertDoesNotThrow(() -> validator.check(contrat));
    }

    @Test
    @DisplayName("Devrait accepter un véhicule en location, réservé pour plus tard")
    void shouldAcceptRentedVehicule() {
        vehiculeEnEtat(EtatVehiculeEnum.EN_LOCATION);
        assertDoesNotThrow(() -> validator.check(contrat));
    }

    @Test
    @DisplayName("Devrait lever ConflictValidationException si le véhicule est en panne")
    void shouldThrowConflictWhenVehiculeIsBroken() {
        vehiculeEnEtat(EtatVehiculeEnum.EN_PANNE);

        ConflictValidationException exception = assertThrows(
                ConflictValidationException.class,
                () -> validator.check(contrat)
        );
        assertTrue(exception.getMessage().contains("panne"));
    }
}
