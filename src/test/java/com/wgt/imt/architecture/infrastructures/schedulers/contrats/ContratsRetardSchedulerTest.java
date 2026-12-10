package com.wgt.imt.architecture.infrastructures.schedulers.contrats;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.ContratsService;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContratsRetardScheduler")
class ContratsRetardSchedulerTest {

    @Mock
    private ContratsService contratsService;

    private ContratsRetardScheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new ContratsRetardScheduler(contratsService);
    }

    private Contrat contrat(final EtatContratEnum etat) {
        return Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 8))
                .etat(etat)
                .build();
    }

    @Test
    @DisplayName("Devrait déclarer les retards puis annuler les contrats bloqués, dans cet ordre")
    void shouldMarkLateContratsThenCancelBlockedOnes() {
        // Given
        Contrat enRetard = contrat(EtatContratEnum.EN_COURS);
        Contrat bloque = contrat(EtatContratEnum.EN_ATTENTE);
        when(contratsService.getContratsADeclarerEnRetard()).thenReturn(List.of(enRetard));
        when(contratsService.getContratsBloquesParUnRetard()).thenReturn(List.of(bloque));

        // When
        scheduler.traiterRetards();

        // Then
        InOrder ordre = inOrder(contratsService);
        ordre.verify(contratsService).marquerEnRetard(enRetard);
        ordre.verify(contratsService).getContratsBloquesParUnRetard();
        ordre.verify(contratsService).annuler(bloque);
    }

    @Test
    @DisplayName("Ne devrait rien modifier s'il n'y a aucun retard")
    void shouldDoNothingWithoutDelay() {
        // Given
        when(contratsService.getContratsADeclarerEnRetard()).thenReturn(List.of());
        when(contratsService.getContratsBloquesParUnRetard()).thenReturn(List.of());

        // When
        scheduler.traiterRetards();

        // Then
        verify(contratsService, never()).marquerEnRetard(any());
        verify(contratsService, never()).annuler(any());
    }
}
