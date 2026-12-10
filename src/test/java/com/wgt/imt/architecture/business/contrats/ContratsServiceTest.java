package com.wgt.imt.architecture.business.contrats;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import com.wgt.imt.architecture.infrastructures.configurations.ClockConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContratsService")
class ContratsServiceTest {

    @Mock
    private ContratsBddService contratsBddService;

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ClockConfiguration.ZONE);

    private ContratsService contratsService;
    private Contrat contrat;

    @BeforeEach
    void setUp() {
        contratsService = new ContratsService(contratsBddService, clock);
        contrat = Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 8))
                .build();
    }

    /**
     * Récupère le contrat transmis à la couche BDD lors de la sauvegarde.
     */
    private Contrat contratSauvegarde() {
        ArgumentCaptor<Contrat> captor = ArgumentCaptor.forClass(Contrat.class);
        verify(contratsBddService).save(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("Devrait retourner tous les contrats")
    void shouldReturnAllContrats() {
        when(contratsBddService.getAll()).thenReturn(List.of(contrat));
        assertEquals(1, contratsService.getAll().size());
    }

    @Test
    @DisplayName("Devrait retourner un contrat par son identifiant")
    void shouldReturnOneContrat() {
        when(contratsBddService.get(contrat.getIdentifier())).thenReturn(Optional.of(contrat));
        assertEquals(Optional.of(contrat), contratsService.getOne(contrat.getIdentifier()));
    }

    @Test
    @DisplayName("Devrait retourner les contrats d'un véhicule")
    void shouldReturnContratsOfVehicule() {
        when(contratsBddService.getAllByVehicule(contrat.getVehiculeIdentifier())).thenReturn(List.of(contrat));
        assertEquals(1, contratsService.getAllByVehicule(contrat.getVehiculeIdentifier()).size());
    }

    @Test
    @DisplayName("Devrait enregistrer un nouveau contrat")
    void shouldCreateContrat() {
        when(contratsBddService.save(contrat)).thenReturn(contrat);
        assertEquals(contrat, contratsService.create(contrat));
    }

    @Test
    @DisplayName("Devrait passer le contrat en cours au démarrage")
    void shouldSetEnCoursWhenStarting() {
        when(contratsBddService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        contratsService.demarrer(contrat);

        assertEquals(EtatContratEnum.EN_COURS, contratSauvegarde().getEtat());
    }

    @Test
    @DisplayName("Devrait passer le contrat terminé avec la date de retour du jour")
    void shouldSetTermineAndReturnDateWhenFinishing() {
        when(contratsBddService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        contratsService.terminer(contrat);

        Contrat sauvegarde = contratSauvegarde();
        assertEquals(EtatContratEnum.TERMINE, sauvegarde.getEtat());
        assertEquals(LocalDate.of(2026, 12, 8), sauvegarde.getReturnDate());
    }

    @Test
    @DisplayName("Devrait passer le contrat annulé")
    void shouldSetAnnuleWhenCancelling() {
        when(contratsBddService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        contratsService.annuler(contrat);

        assertEquals(EtatContratEnum.ANNULE, contratSauvegarde().getEtat());
    }

    @Test
    @DisplayName("Devrait garder le même identifiant lors d'un changement d'état")
    void shouldKeepIdentifierWhenChangingEtat() {
        when(contratsBddService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        contratsService.demarrer(contrat);

        assertEquals(contrat.getIdentifier(), contratSauvegarde().getIdentifier());
    }

    @Test
    @DisplayName("Devrait passer le contrat en retard")
    void shouldSetEnRetard() {
        when(contratsBddService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        contratsService.marquerEnRetard(contrat);

        assertEquals(EtatContratEnum.EN_RETARD, contratSauvegarde().getEtat());
    }

    @Test
    @DisplayName("Devrait déclarer en retard seulement les contrats en cours dont la date de fin est dépassée")
    void shouldFindContratsToMarkLate() {
        // Given : aujourd'hui est le 8 décembre
        Contrat finiHier = contrat.toBuilder().identifier(UUID.randomUUID()).etat(EtatContratEnum.EN_COURS).endDate(LocalDate.of(2026, 12, 7)).build();
        Contrat finitAujourdhui = contrat.toBuilder().identifier(UUID.randomUUID()).etat(EtatContratEnum.EN_COURS).endDate(LocalDate.of(2026, 12, 8)).build();
        when(contratsBddService.getAllByEtat(EtatContratEnum.EN_COURS)).thenReturn(List.of(finiHier, finitAujourdhui));

        // When & Then
        assertEquals(List.of(finiHier), List.copyOf(contratsService.getContratsADeclarerEnRetard()));
    }

    @Test
    @DisplayName("Devrait trouver les contrats en attente bloqués par un retard sur le même véhicule")
    void shouldFindContratsBlockedByDelay() {
        // Given : aujourd'hui est le 8 décembre
        UUID vehicule = contrat.getVehiculeIdentifier();
        Contrat enRetard = contrat.toBuilder().identifier(UUID.randomUUID()).etat(EtatContratEnum.EN_RETARD).build();
        Contrat commenceAujourdhui = contrat.toBuilder().identifier(UUID.randomUUID()).startDate(LocalDate.of(2026, 12, 8)).endDate(LocalDate.of(2026, 12, 12)).build();
        Contrat commencePlusTard = contrat.toBuilder().identifier(UUID.randomUUID()).startDate(LocalDate.of(2026, 12, 10)).endDate(LocalDate.of(2026, 12, 12)).build();
        Contrat dejaAnnule = commenceAujourdhui.toBuilder().identifier(UUID.randomUUID()).etat(EtatContratEnum.ANNULE).build();
        when(contratsBddService.getAllByEtat(EtatContratEnum.EN_RETARD)).thenReturn(List.of(enRetard));
        when(contratsBddService.getAllByVehicule(vehicule)).thenReturn(List.of(enRetard, commenceAujourdhui, commencePlusTard, dejaAnnule));

        // When & Then
        assertEquals(List.of(commenceAujourdhui), List.copyOf(contratsService.getContratsBloquesParUnRetard()));
    }
}
