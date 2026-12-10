package com.wgt.imt.architecture.interfaces.events.contrats;

import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import com.wgt.imt.architecture.infrastructures.events.contrats.model.EtatContratEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EtatContratEventListener")
class EtatContratEventListenerTest {

    @Mock
    private VehiculesBddService vehiculesBddService;

    @InjectMocks
    private EtatContratEventListener listener;

    private EtatContratEvent event(final Vehicule vehicule, final EtatContratEnum etat) {
        return new EtatContratEvent(this, UUID.randomUUID(), UUID.randomUUID(), vehicule.getIdentifier(), etat, "Test");
    }

    @Test
    @DisplayName("Devrait passer le véhicule EN_LOCATION quand le contrat démarre")
    void shouldSetEnLocationWhenContratStarts() {
        final Vehicule vehicule = Vehicule.builder().etat(EtatVehiculeEnum.DISPONIBLE).build();
        when(vehiculesBddService.get(vehicule.getIdentifier())).thenReturn(Optional.of(vehicule));

        listener.onApplicationEvent(event(vehicule, EtatContratEnum.EN_COURS));

        verify(vehiculesBddService).save(vehicule.toBuilder().etat(EtatVehiculeEnum.EN_LOCATION).build());
    }

    @Test
    @DisplayName("Devrait remettre le véhicule DISPONIBLE quand le contrat se termine")
    void shouldSetDisponibleWhenContratEnds() {
        final Vehicule vehicule = Vehicule.builder().etat(EtatVehiculeEnum.EN_LOCATION).build();
        when(vehiculesBddService.get(vehicule.getIdentifier())).thenReturn(Optional.of(vehicule));

        listener.onApplicationEvent(event(vehicule, EtatContratEnum.TERMINE));

        verify(vehiculesBddService).save(vehicule.toBuilder().etat(EtatVehiculeEnum.DISPONIBLE).build());
    }

    @Test
    @DisplayName("Ne devrait pas modifier un véhicule EN_PANNE quand le contrat se termine")
    void shouldNotChangeVehiculeEnPanneWhenContratEnds() {
        final Vehicule vehicule = Vehicule.builder().etat(EtatVehiculeEnum.EN_PANNE).build();
        when(vehiculesBddService.get(vehicule.getIdentifier())).thenReturn(Optional.of(vehicule));

        listener.onApplicationEvent(event(vehicule, EtatContratEnum.TERMINE));

        verify(vehiculesBddService, never()).save(any());
    }

    @Test
    @DisplayName("Devrait échouer quand le véhicule n'existe pas")
    void shouldThrowWhenVehiculeNotFound() {
        final Vehicule vehicule = Vehicule.builder().build();
        when(vehiculesBddService.get(vehicule.getIdentifier())).thenReturn(Optional.empty());

        assertThrows(NotFoundValidationException.class,
                () -> listener.onApplicationEvent(event(vehicule, EtatContratEnum.EN_COURS)));
    }
}
