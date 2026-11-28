package com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.mappers;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.entities.ContratEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ContratBddMapper")
class ContratBddMapperTest {

    private final ContratBddMapper mapper = new ContratBddMapper();

    @Test
    @DisplayName("Devrait retrouver le même contrat après un aller-retour en entité")
    void shouldKeepContratAfterRoundTrip() {
        // Given
        Contrat contrat = Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 8))
                .returnDate(LocalDate.of(2026, 12, 9))
                .etat(EtatContratEnum.TERMINE)
                .build();

        // When
        ContratEntity entity = mapper.to(contrat);

        // Then
        assertEquals(contrat.getIdentifier().toString(), entity.getIdentifier());
        assertEquals("TERMINE", entity.getEtat());
        assertEquals(contrat, mapper.from(entity));
    }



    @Test
    @DisplayName("Devrait retourner INCONNU pour un état stocké invalide")
    void shouldReturnInconnuForInvalidStoredEtat() {
        // Given
        ContratEntity entity = ContratEntity.builder()
                .identifier(UUID.randomUUID().toString())
                .clientIdentifier(UUID.randomUUID().toString())
                .vehiculeIdentifier(UUID.randomUUID().toString())
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 8))
                .etat("PERDU")
                .build();

        // When
        Contrat contrat = mapper.from(entity);

        // Then
        assertEquals(EtatContratEnum.INCONNU, contrat.getEtat());
    }
}