package com.wgt.imt.architecture.business.vehicules;

import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("VehiculesService")
class VehiculesServiceTest {

    @Mock
    private VehiculesBddService vehiculesBddService;

    @InjectMocks
    private VehiculesService vehiculesService;

    private Vehicule vehicule;

    @BeforeEach
    void setUp() {
        vehicule = Vehicule.builder()
                .brand("Renault")
                .model("Clio")
                .registration("AB-123-CD")
                .build();
    }

    @Test
    @DisplayName("Devrait retourner tous les véhicules")
    void shouldReturnAllVehicules() {
        when(vehiculesBddService.getAll()).thenReturn(List.of(vehicule));

        assertEquals(List.of(vehicule), vehiculesService.getAll());
    }

    @Test
    @DisplayName("Devrait retourner un véhicule par son identifiant")
    void shouldReturnVehiculeByIdentifier() {
        when(vehiculesBddService.get(vehicule.getIdentifier())).thenReturn(Optional.of(vehicule));

        assertEquals(Optional.of(vehicule), vehiculesService.getOne(vehicule.getIdentifier()));
    }

    @Test
    @DisplayName("Devrait enregistrer un nouveau véhicule")
    void shouldCreateVehicule() {
        when(vehiculesBddService.save(vehicule)).thenReturn(vehicule);

        assertEquals(vehicule, vehiculesService.create(vehicule));
    }

    @Test
    @DisplayName("Devrait enregistrer le véhicule avec son nouvel état")
    void shouldSaveVehiculeWithNewEtat() {
        Vehicule enPanne = vehicule.toBuilder().etat(EtatVehiculeEnum.EN_PANNE).build();
        when(vehiculesBddService.save(enPanne)).thenReturn(enPanne);

        assertEquals(EtatVehiculeEnum.EN_PANNE, vehiculesService.changerEtat(vehicule, EtatVehiculeEnum.EN_PANNE).getEtat());
    }

    @Test
    @DisplayName("Devrait supprimer un véhicule")
    void shouldDeleteVehicule() {
        UUID identifier = UUID.randomUUID();

        vehiculesService.delete(identifier);

        verify(vehiculesBddService).delete(identifier);
    }
}
