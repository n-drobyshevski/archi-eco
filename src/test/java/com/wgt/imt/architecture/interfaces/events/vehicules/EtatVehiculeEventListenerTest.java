package com.wgt.imt.architecture.interfaces.events.vehicules;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.contrats.ContratsService;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.events.vehicules.model.EtatVehiculeEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EtatVehiculeEventListener")
class EtatVehiculeEventListenerTest {

    @Mock
    private ContratsService contratsService;

    private EtatVehiculeEventListener listener;
    private UUID vehiculeIdentifier;

    @BeforeEach
    void setUp() {
        listener = new EtatVehiculeEventListener(contratsService);
        vehiculeIdentifier = UUID.randomUUID();
    }

    private Contrat contrat(final EtatContratEnum etat) {
        return Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(vehiculeIdentifier)
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 8))
                .etat(etat)
                .build();
    }

    @Test
    @DisplayName("Devrait annuler uniquement les contrats en attente d'un véhicule en panne")
    void shouldCancelOnlyWaitingContratsWhenVehiculeBreaksDown() {
        // Given
        Contrat enAttente = contrat(EtatContratEnum.EN_ATTENTE);
        Contrat enCours = contrat(EtatContratEnum.EN_COURS);
        Contrat termine = contrat(EtatContratEnum.TERMINE);
        when(contratsService.getAllByVehicule(vehiculeIdentifier)).thenReturn(List.of(enAttente, enCours, termine));

        // When
        listener.onApplicationEvent(new EtatVehiculeEvent(this, vehiculeIdentifier, EtatVehiculeEnum.EN_PANNE, "Panne"));

        // Then
        verify(contratsService).annuler(enAttente);
        verify(contratsService, never()).annuler(enCours);
        verify(contratsService, never()).annuler(termine);
    }

    @Test
    @DisplayName("Ne devrait rien faire si le véhicule n'est pas en panne")
    void shouldIgnoreOtherEtats() {
        // When
        listener.onApplicationEvent(new EtatVehiculeEvent(this, vehiculeIdentifier, EtatVehiculeEnum.DISPONIBLE, "Réparé"));

        // Then
        verifyNoInteractions(contratsService);
    }

    @Test
    @DisplayName("Ne devrait rien annuler si le véhicule n'a aucun contrat")
    void shouldDoNothingWhenVehiculeHasNoContrat() {
        // Given
        when(contratsService.getAllByVehicule(vehiculeIdentifier)).thenReturn(List.of());

        // When
        listener.onApplicationEvent(new EtatVehiculeEvent(this, vehiculeIdentifier, EtatVehiculeEnum.EN_PANNE, "Panne"));

        // Then
        verify(contratsService, never()).annuler(any());
    }
}