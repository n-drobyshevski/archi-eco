package com.wgt.imt.architecture.business.vehicules.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("VehiculeEtatValidatorStep")
class VehiculeEtatValidatorStepTest {

    @Mock
    private VehiculesBddService vehiculesBddService;

    private VehiculeEtatValidatorStep validator;
    private Vehicule enBase;

    @BeforeEach
    void setUp() {
        validator = new VehiculeEtatValidatorStep(vehiculesBddService);
        enBase = Vehicule.builder().registration("AB-123-CD").build();
    }

    private Vehicule demande(final EtatVehiculeEnum etat) {
        return enBase.toBuilder().etat(etat).build();
    }

    private void enBaseAvecEtat(final EtatVehiculeEnum etat) {
        when(vehiculesBddService.get(enBase.getIdentifier())).thenReturn(Optional.of(enBase.toBuilder().etat(etat).build()));
    }

    @Test
    @DisplayName("Devrait accepter DISPONIBLE vers EN_PANNE")
    void shouldAcceptDisponibleToEnPanne() {
        enBaseAvecEtat(EtatVehiculeEnum.DISPONIBLE);

        assertDoesNotThrow(() -> validator.check(demande(EtatVehiculeEnum.EN_PANNE)));
    }

    @Test
    @DisplayName("Devrait accepter EN_LOCATION vers EN_PANNE")
    void shouldAcceptEnLocationToEnPanne() {
        enBaseAvecEtat(EtatVehiculeEnum.EN_LOCATION);

        assertDoesNotThrow(() -> validator.check(demande(EtatVehiculeEnum.EN_PANNE)));
    }

    @Test
    @DisplayName("Devrait accepter EN_PANNE vers DISPONIBLE")
    void shouldAcceptEnPanneToDisponible() {
        enBaseAvecEtat(EtatVehiculeEnum.EN_PANNE);

        assertDoesNotThrow(() -> validator.check(demande(EtatVehiculeEnum.DISPONIBLE)));
    }

    @Test
    @DisplayName("Devrait refuser EN_LOCATION vers DISPONIBLE")
    void shouldRejectEnLocationToDisponible() {
        enBaseAvecEtat(EtatVehiculeEnum.EN_LOCATION);

        assertThrows(ConflictValidationException.class, () -> validator.check(demande(EtatVehiculeEnum.DISPONIBLE)));
    }

    @Test
    @DisplayName("Devrait refuser un état autre que DISPONIBLE ou EN_PANNE")
    void shouldRejectUnacceptableEtat() {
        assertThrows(ConstraintValidationException.class, () -> validator.check(demande(EtatVehiculeEnum.EN_LOCATION)));
        assertThrows(ConstraintValidationException.class, () -> validator.check(demande(EtatVehiculeEnum.INCONNU)));
    }

    @Test
    @DisplayName("Devrait lever NotFoundValidationException si le véhicule n'existe pas")
    void shouldThrowNotFoundWhenVehiculeDoesNotExist() {
        when(vehiculesBddService.get(enBase.getIdentifier())).thenReturn(Optional.empty());

        assertThrows(NotFoundValidationException.class, () -> validator.check(demande(EtatVehiculeEnum.EN_PANNE)));
    }
}
