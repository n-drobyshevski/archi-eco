package com.wgt.imt.architecture.business.vehicules;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.common.model.MotorisationEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("VehiculesServiceValidator")
class VehiculesServiceValidatorTest {

    @Mock
    private VehiculesBddService vehiculesBddService;

    @Mock
    private ContratsBddService contratsBddService;

    private VehiculesServiceValidator vehiculesService;
    private Vehicule vehicule;

    @BeforeEach
    void setUp() {
        vehiculesService = new VehiculesServiceValidator(vehiculesBddService, contratsBddService);
        vehicule = Vehicule.builder()
                .brand("Renault")
                .model("Clio")
                .motorisation(MotorisationEnum.ESSENCE)
                .color("Bleu")
                .registration("AB-123-CD")
                .acquisitionDate(LocalDate.of(2025, 3, 14))
                .build();
    }

    @Test
    @DisplayName("Devrait valider et enregistrer un nouveau véhicule")
    void shouldValidateAndCreateVehicule() {
        when(vehiculesBddService.getAll()).thenReturn(List.of());
        when(vehiculesBddService.save(vehicule)).thenReturn(vehicule);

        assertEquals(vehicule, vehiculesService.create(vehicule));
    }

    @Test
    @DisplayName("Ne devrait pas enregistrer un véhicule aux champs invalides")
    void shouldRejectVehiculeWithInvalidConstraints() {
        Vehicule invalide = vehicule.toBuilder().registration("123").build();

        assertThrows(ConstraintValidationException.class, () -> vehiculesService.create(invalide));

        verify(vehiculesBddService, never()).save(any());
    }

    @Test
    @DisplayName("Ne devrait pas enregistrer un véhicule dont l'immatriculation existe déjà")
    void shouldRejectDuplicateRegistration() {
        when(vehiculesBddService.getAll()).thenReturn(List.of(vehicule.toBuilder().identifier(UUID.randomUUID()).build()));

        assertThrows(ConflictValidationException.class, () -> vehiculesService.create(vehicule));

        verify(vehiculesBddService, never()).save(any());
    }

    @Test
    @DisplayName("Devrait déclarer un véhicule en panne")
    void shouldChangeEtatToEnPanne() {
        Vehicule enPanne = vehicule.toBuilder().etat(EtatVehiculeEnum.EN_PANNE).build();
        when(vehiculesBddService.get(vehicule.getIdentifier())).thenReturn(Optional.of(vehicule));
        when(vehiculesBddService.save(enPanne)).thenReturn(enPanne);

        assertEquals(EtatVehiculeEnum.EN_PANNE, vehiculesService.changerEtat(vehicule, EtatVehiculeEnum.EN_PANNE).getEtat());
    }

    @Test
    @DisplayName("Ne devrait pas changer l'état vers EN_LOCATION")
    void shouldRejectEnLocationEtat() {
        assertThrows(ConstraintValidationException.class, () -> vehiculesService.changerEtat(vehicule, EtatVehiculeEnum.EN_LOCATION));

        verify(vehiculesBddService, never()).save(any());
    }

    @Test
    @DisplayName("Devrait supprimer un véhicule sans contrat actif")
    void shouldDeleteVehiculeWithoutActiveContrat() {
        when(vehiculesBddService.get(vehicule.getIdentifier())).thenReturn(Optional.of(vehicule));
        when(contratsBddService.getAllByVehicule(vehicule.getIdentifier())).thenReturn(List.of());

        vehiculesService.delete(vehicule.getIdentifier());

        verify(vehiculesBddService).delete(vehicule.getIdentifier());
    }

    @Test
    @DisplayName("Ne devrait pas supprimer un véhicule qui a un contrat en cours")
    void shouldRejectDeleteWhenContratIsActive() {
        Contrat enCours = Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(vehicule.getIdentifier())
                .etat(EtatContratEnum.EN_COURS)
                .build();
        when(vehiculesBddService.get(vehicule.getIdentifier())).thenReturn(Optional.of(vehicule));
        when(contratsBddService.getAllByVehicule(vehicule.getIdentifier())).thenReturn(List.of(enCours));

        assertThrows(ConflictValidationException.class, () -> vehiculesService.delete(vehicule.getIdentifier()));

        verify(vehiculesBddService, never()).delete(any());
    }

    @Test
    @DisplayName("Ne devrait pas supprimer un véhicule inconnu")
    void shouldRejectDeleteOfUnknownVehicule() {
        when(vehiculesBddService.get(vehicule.getIdentifier())).thenReturn(Optional.empty());

        assertThrows(NotFoundValidationException.class, () -> vehiculesService.delete(vehicule.getIdentifier()));

        verify(vehiculesBddService, never()).delete(any());
    }
}
