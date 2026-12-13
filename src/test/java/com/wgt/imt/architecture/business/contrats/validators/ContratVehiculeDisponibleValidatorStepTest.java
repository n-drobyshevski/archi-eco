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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContratVehiculeDisponibleValidatorStep")
class ContratVehiculeDisponibleValidatorStepTest {

    @Mock
    private VehiculesBddService vehiculesBddService;

    private ContratVehiculeDisponibleValidatorStep validator;
    private Contrat contrat;

    @BeforeEach
    void setUp() {
        validator = new ContratVehiculeDisponibleValidatorStep(vehiculesBddService);
        contrat = Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 8))
                .build();
    }

    @Test
    @DisplayName("Devrait accepter un véhicule disponible")
    void shouldAcceptAvailableVehicule() {
        when(vehiculesBddService.get(contrat.getVehiculeIdentifier()))
                .thenReturn(Optional.of(Vehicule.builder().etat(EtatVehiculeEnum.DISPONIBLE).build()));

        assertDoesNotThrow(() -> validator.check(contrat));
    }

    @ParameterizedTest
    @EnumSource(value = EtatVehiculeEnum.class, names = {"EN_LOCATION", "EN_PANNE"})
    @DisplayName("Devrait lever ConflictValidationException si le véhicule n'est pas disponible")
    void shouldThrowConflictWhenVehiculeIsNotAvailable(final EtatVehiculeEnum etat) {
        when(vehiculesBddService.get(contrat.getVehiculeIdentifier()))
                .thenReturn(Optional.of(Vehicule.builder().etat(etat).build()));

        ConflictValidationException exception = assertThrows(
                ConflictValidationException.class,
                () -> validator.check(contrat)
        );
        assertTrue(exception.getMessage().contains(etat.name()));
    }

    @Test
    @DisplayName("Devrait lever ConflictValidationException si le véhicule a disparu")
    void shouldThrowConflictWhenVehiculeIsMissing() {
        when(vehiculesBddService.get(contrat.getVehiculeIdentifier())).thenReturn(Optional.empty());

        assertThrows(ConflictValidationException.class, () -> validator.check(contrat));
    }
}
