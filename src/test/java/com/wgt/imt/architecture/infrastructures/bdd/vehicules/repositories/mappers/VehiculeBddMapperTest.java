package com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.mappers;

import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.common.model.MotorisationEnum;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.entities.VehiculeEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("VehiculeBddMapper")
class VehiculeBddMapperTest {

    private final VehiculeBddMapper mapper = new VehiculeBddMapper();

    @Test
    @DisplayName("Devrait retrouver le même véhicule après un aller-retour en entité")
    void shouldKeepVehiculeAfterRoundTrip() {
        // Given
        Vehicule vehicule = Vehicule.builder()
                .brand("Renault")
                .model("Clio")
                .motorisation(MotorisationEnum.HYBRIDE)
                .color("Bleu")
                .registration("AB-123-CD")
                .acquisitionDate(LocalDate.of(2025, 3, 14))
                .etat(EtatVehiculeEnum.EN_PANNE)
                .build();

        // When
        VehiculeEntity entity = mapper.to(vehicule);

        // Then
        assertEquals(vehicule.getIdentifier().toString(), entity.getIdentifier());
        assertEquals("HYBRIDE", entity.getMotorisation());
        assertEquals("EN_PANNE", entity.getEtat());
        assertEquals(vehicule, mapper.from(entity));
    }

    @Test
    @DisplayName("Devrait retourner INCONNU pour une motorisation et un état stockés invalides")
    void shouldReturnInconnuForInvalidStoredEnums() {
        // Given
        VehiculeEntity entity = VehiculeEntity.builder()
                .identifier(UUID.randomUUID().toString())
                .motorisation("VAPEUR")
                .etat("PERDU")
                .build();

        // When
        Vehicule vehicule = mapper.from(entity);

        // Then
        assertEquals(MotorisationEnum.INCONNU, vehicule.getMotorisation());
        assertEquals(EtatVehiculeEnum.INCONNU, vehicule.getEtat());
    }
}
