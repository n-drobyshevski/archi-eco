package com.wgt.imt.architecture.business.contrats;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.clients.ClientsBddService;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import com.wgt.imt.architecture.infrastructures.configurations.ClockConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContratsServiceValidator")
class ContratsServiceValidatorTest {

    @Mock
    private ContratsBddService contratsBddService;

    @Mock
    private ClientsBddService clientsBddService;

    @Mock
    private VehiculesBddService vehiculesBddService;

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ClockConfiguration.ZONE);

    private ContratsServiceValidator contratsService;
    private Contrat contrat;

    @BeforeEach
    void setUp() {
        contratsService = new ContratsServiceValidator(contratsBddService, clientsBddService, vehiculesBddService, clock);
        contrat = Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(LocalDate.of(2026, 12, 5))
                .endDate(LocalDate.of(2026, 12, 10))
                .build();
    }

    private void vehiculeEnEtat(final EtatVehiculeEnum etat) {
        when(vehiculesBddService.get(contrat.getVehiculeIdentifier()))
                .thenReturn(Optional.of(Vehicule.builder().etat(etat).build()));
    }

    private void clientEtVehiculeExistent(final EtatVehiculeEnum etat) {
        when(clientsBddService.exist(contrat.getClientIdentifier())).thenReturn(true);
        when(vehiculesBddService.exist(contrat.getVehiculeIdentifier())).thenReturn(true);
        vehiculeEnEtat(etat);
    }

    @Nested
    @DisplayName("create(Contrat)")
    class Create {

        @Test
        @DisplayName("Devrait valider et enregistrer un nouveau contrat")
        void shouldValidateAndCreateContrat() {
            // Given
            clientEtVehiculeExistent(EtatVehiculeEnum.DISPONIBLE);
            when(contratsBddService.getAllByVehicule(contrat.getVehiculeIdentifier())).thenReturn(Collections.emptySet());
            when(contratsBddService.save(contrat)).thenReturn(contrat);

            // When & Then
            assertEquals(contrat, contratsService.create(contrat));
            verify(contratsBddService).save(contrat);
        }

        @Test
        @DisplayName("Ne devrait pas enregistrer un contrat sans dates")
        void shouldRejectContratWithoutDates() {
            // Given
            Contrat invalide = contrat.toBuilder().startDate(null).build();

            // When & Then
            assertThrows(ConstraintValidationException.class, () -> contratsService.create(invalide));
            verify(contratsBddService, never()).save(any());
        }

        @Test
        @DisplayName("Ne devrait pas enregistrer un contrat dont le client n'existe pas")
        void shouldRejectContratWithUnknownClient() {
            // Given
            when(clientsBddService.exist(contrat.getClientIdentifier())).thenReturn(false);

            // When & Then
            assertThrows(NotFoundValidationException.class, () -> contratsService.create(contrat));
            verify(contratsBddService, never()).save(any());
        }

        @Test
        @DisplayName("Ne devrait pas enregistrer un contrat qui chevauche un autre")
        void shouldRejectOverlappingContrat() {
            // Given
            Contrat existant = contrat.toBuilder().identifier(UUID.randomUUID()).build();
            clientEtVehiculeExistent(EtatVehiculeEnum.DISPONIBLE);
            when(contratsBddService.getAllByVehicule(contrat.getVehiculeIdentifier())).thenReturn(Collections.singleton(existant));

            // When & Then
            assertThrows(ConflictValidationException.class, () -> contratsService.create(contrat));
            verify(contratsBddService, never()).save(any());
        }

        @Test
        @DisplayName("Ne devrait pas enregistrer un contrat dont le véhicule n'existe pas")
        void shouldRejectContratWithUnknownVehicule() {
            // Given
            when(clientsBddService.exist(contrat.getClientIdentifier())).thenReturn(true);
            when(vehiculesBddService.exist(contrat.getVehiculeIdentifier())).thenReturn(false);

            // When & Then
            assertThrows(NotFoundValidationException.class, () -> contratsService.create(contrat));
            verify(contratsBddService, never()).save(any());
        }

        @Test
        @DisplayName("Ne devrait pas enregistrer un contrat sur un véhicule en panne")
        void shouldRejectContratOnBrokenVehicule() {
            // Given
            clientEtVehiculeExistent(EtatVehiculeEnum.EN_PANNE);

            // When & Then
            assertThrows(ConflictValidationException.class, () -> contratsService.create(contrat));
            verify(contratsBddService, never()).save(any());
        }
    }

    @Nested
    @DisplayName("demarrer(Contrat)")
    class Demarrer {

        @Test
        @DisplayName("Devrait démarrer un contrat en attente dont la date de début est atteinte")
        void shouldStartContrat() {
            // Given
            when(contratsBddService.get(contrat.getIdentifier())).thenReturn(Optional.of(contrat));
            vehiculeEnEtat(EtatVehiculeEnum.DISPONIBLE);
            when(contratsBddService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

            // When
            Contrat result = contratsService.demarrer(contrat);

            // Then
            assertEquals(EtatContratEnum.EN_COURS, result.getEtat());
        }

        @Test
        @DisplayName("Ne devrait pas démarrer un contrat avant sa date de début")
        void shouldRejectStartBeforeStartDate() {
            // Given
            Contrat futur = contrat.toBuilder().startDate(LocalDate.of(2026, 12, 7)).build();
            when(contratsBddService.get(futur.getIdentifier())).thenReturn(Optional.of(futur));

            // When & Then
            assertThrows(ConflictValidationException.class, () -> contratsService.demarrer(futur));
            verify(contratsBddService, never()).save(any());
        }

        @Test
        @DisplayName("Ne devrait pas démarrer un contrat déjà terminé")
        void shouldRejectStartOfFinishedContrat() {
            // Given
            Contrat termine = contrat.toBuilder().etat(EtatContratEnum.TERMINE).build();
            when(contratsBddService.get(termine.getIdentifier())).thenReturn(Optional.of(termine));

            // When & Then
            assertThrows(ConflictValidationException.class, () -> contratsService.demarrer(termine));
            verify(contratsBddService, never()).save(any());
        }

        @Test
        @DisplayName("Ne devrait pas démarrer un contrat si le véhicule est encore loué")
        void shouldRejectStartWhenVehiculeIsNotAvailable() {
            // Given
            when(contratsBddService.get(contrat.getIdentifier())).thenReturn(Optional.of(contrat));
            vehiculeEnEtat(EtatVehiculeEnum.EN_LOCATION);

            // When & Then
            assertThrows(ConflictValidationException.class, () -> contratsService.demarrer(contrat));
            verify(contratsBddService, never()).save(any());
        }
    }

    @Nested
    @DisplayName("terminer(Contrat)")
    class Terminer {

        @Test
        @DisplayName("Devrait terminer un contrat en cours")
        void shouldFinishContratEnCours() {
            // Given
            Contrat enCours = contrat.toBuilder().etat(EtatContratEnum.EN_COURS).build();
            when(contratsBddService.get(enCours.getIdentifier())).thenReturn(Optional.of(enCours));
            when(contratsBddService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

            // When
            Contrat result = contratsService.terminer(enCours);

            // Then
            assertEquals(EtatContratEnum.TERMINE, result.getEtat());
            assertEquals(LocalDate.of(2026, 12, 5), result.getReturnDate());
        }

        @Test
        @DisplayName("Ne devrait pas terminer un contrat en attente")
        void shouldRejectFinishOfWaitingContrat() {
            // Given
            when(contratsBddService.get(contrat.getIdentifier())).thenReturn(Optional.of(contrat));

            // When & Then
            assertThrows(ConflictValidationException.class, () -> contratsService.terminer(contrat));
            verify(contratsBddService, never()).save(any());
        }
    }

    @Nested
    @DisplayName("annuler(Contrat)")
    class Annuler {

        @Test
        @DisplayName("Devrait annuler un contrat en attente")
        void shouldCancelWaitingContrat() {
            // Given
            when(contratsBddService.get(contrat.getIdentifier())).thenReturn(Optional.of(contrat));
            when(contratsBddService.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

            // When
            Contrat result = contratsService.annuler(contrat);

            // Then
            assertEquals(EtatContratEnum.ANNULE, result.getEtat());
        }

        @Test
        @DisplayName("Ne devrait pas annuler un contrat en cours")
        void shouldRejectCancelOfRunningContrat() {
            // Given
            Contrat enCours = contrat.toBuilder().etat(EtatContratEnum.EN_COURS).build();
            when(contratsBddService.get(enCours.getIdentifier())).thenReturn(Optional.of(enCours));

            // When & Then
            assertThrows(ConflictValidationException.class, () -> contratsService.annuler(enCours));
            verify(contratsBddService, never()).save(any());
        }
    }
}