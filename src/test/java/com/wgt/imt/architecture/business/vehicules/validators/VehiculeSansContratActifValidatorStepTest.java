package com.wgt.imt.architecture.business.vehicules.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("VehiculeSansContratActifValidatorStep")
class VehiculeSansContratActifValidatorStepTest {

    @Mock
    private ContratsBddService contratsBddService;

    private VehiculeSansContratActifValidatorStep validator;
    private Vehicule vehicule;

    @BeforeEach
    void setUp() {
        validator = new VehiculeSansContratActifValidatorStep(contratsBddService);
        vehicule = Vehicule.builder().registration("AB-123-CD").build();
    }

    private void contratAvecEtat(final EtatContratEnum etat) {
        Contrat contrat = Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(vehicule.getIdentifier())
                .etat(etat)
                .build();
        when(contratsBddService.getAllByVehicule(vehicule.getIdentifier())).thenReturn(List.of(contrat));
    }

    @ParameterizedTest
    @EnumSource(value = EtatContratEnum.class, names = {"EN_ATTENTE", "EN_COURS", "EN_RETARD"})
    @DisplayName("Devrait refuser la suppression si un contrat est actif")
    void shouldRejectWhenContratIsActive(final EtatContratEnum etat) {
        contratAvecEtat(etat);

        assertThrows(ConflictValidationException.class, () -> validator.check(vehicule));
    }

    @ParameterizedTest
    @EnumSource(value = EtatContratEnum.class, names = {"TERMINE", "ANNULE"})
    @DisplayName("Devrait accepter la suppression si les contrats sont terminés ou annulés")
    void shouldAcceptWhenContratIsOver(final EtatContratEnum etat) {
        contratAvecEtat(etat);

        assertDoesNotThrow(() -> validator.check(vehicule));
    }

    @Test
    @DisplayName("Devrait accepter la suppression si le véhicule n'a aucun contrat")
    void shouldAcceptWhenNoContrat() {
        when(contratsBddService.getAllByVehicule(vehicule.getIdentifier())).thenReturn(List.of());

        assertDoesNotThrow(() -> validator.check(vehicule));
    }
}
