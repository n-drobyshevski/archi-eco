package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContratChevauchementValidatorStep")
class ContratChevauchementValidatorStepTest {

    @Mock
    private ContratsBddService contratsBddService;

    private ContratChevauchementValidatorStep validator;
    private UUID vehiculeIdentifier;
    private Contrat existant;

    @BeforeEach
    void setUp() {
        validator = new ContratChevauchementValidatorStep(contratsBddService);
        vehiculeIdentifier = UUID.randomUUID();
        existant = Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(vehiculeIdentifier)
                .startDate(LocalDate.of(2026, 12, 5))
                .endDate(LocalDate.of(2026, 12, 10))
                .etat(EtatContratEnum.EN_ATTENTE)
                .build();
    }

    private Contrat candidat(final int jourDebut, final int jourFin) {
        return Contrat.builder()
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(vehiculeIdentifier)
                .startDate(LocalDate.of(2026, 12, jourDebut))
                .endDate(LocalDate.of(2026, 12, jourFin))
                .build();
    }

    @Test
    @DisplayName("Devrait accepter une période qui finit avant le contrat existant")
    void shouldAcceptPeriodEndingBefore() {
        when(contratsBddService.getAllByVehicule(vehiculeIdentifier)).thenReturn(List.of(existant));
        assertDoesNotThrow(() -> validator.check(candidat(1, 4)));
    }

    @Test
    @DisplayName("Devrait accepter une période qui commence après le contrat existant")
    void shouldAcceptPeriodStartingAfter() {
        when(contratsBddService.getAllByVehicule(vehiculeIdentifier)).thenReturn(List.of(existant));
        assertDoesNotThrow(() -> validator.check(candidat(11, 14)));
    }

    @Test
    @DisplayName("Devrait refuser une période qui partage le premier jour du contrat existant")
    void shouldRejectPeriodSharingFirstDay() {
        when(contratsBddService.getAllByVehicule(vehiculeIdentifier)).thenReturn(List.of(existant));
        assertThrows(ConflictValidationException.class, () -> validator.check(candidat(3, 5)));
    }

    @Test
    @DisplayName("Devrait refuser une période qui déborde sur la fin du contrat existant")
    void shouldRejectPeriodOverlappingEnd() {
        when(contratsBddService.getAllByVehicule(vehiculeIdentifier)).thenReturn(List.of(existant));
        assertThrows(ConflictValidationException.class, () -> validator.check(candidat(8, 12)));
    }

    @Test
    @DisplayName("Devrait refuser une période contenue dans le contrat existant")
    void shouldRejectPeriodInsideExisting() {
        when(contratsBddService.getAllByVehicule(vehiculeIdentifier)).thenReturn(List.of(existant));
        assertThrows(ConflictValidationException.class, () -> validator.check(candidat(6, 7)));
    }

    @Test
    @DisplayName("Devrait ignorer un contrat annulé")
    void shouldIgnoreCancelledContrat() {
        Contrat annule = existant.toBuilder().etat(EtatContratEnum.ANNULE).build();
        when(contratsBddService.getAllByVehicule(vehiculeIdentifier)).thenReturn(List.of(annule));
        assertDoesNotThrow(() -> validator.check(candidat(6, 7)));
    }

    @Test
    @DisplayName("Ne devrait pas considérer le contrat lui-même comme un chevauchement")
    void shouldNotConflictWithItself() {
        when(contratsBddService.getAllByVehicule(vehiculeIdentifier)).thenReturn(List.of(existant));
        assertDoesNotThrow(() -> validator.check(existant));
    }
}