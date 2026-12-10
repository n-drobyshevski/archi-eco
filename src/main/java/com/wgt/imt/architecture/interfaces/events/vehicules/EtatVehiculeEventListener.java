package com.wgt.imt.architecture.interfaces.events.vehicules;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.contrats.ContratsService;
import com.wgt.imt.architecture.infrastructures.events.vehicules.model.EtatVehiculeEvent;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Écouteur des changements d'état des véhicules.
 * Lorsqu'un véhicule est déclaré en panne, ses contrats en attente sont annulés automatiquement.
 * L'exécution est asynchrone pour ne pas bloquer le traitement principal.
 */
@Log4j2
@Service
@AllArgsConstructor
public class EtatVehiculeEventListener implements ApplicationListener<EtatVehiculeEvent> {

    /**
     * Service métier pour la gestion des contrats (le nom du champ désigne le service sans validation)
     */
    private final ContratsService contratsService;

    /**
     * Annule les contrats en attente du véhicule s'il vient d'être déclaré en panne.
     * Méthode exécutée de manière asynchrone.
     *
     * @param event l'événement contenant le véhicule et son nouvel état
     */
    @Async
    @Override
    public void onApplicationEvent(final EtatVehiculeEvent event) {
        if (event.getEtat() != EtatVehiculeEnum.EN_PANNE) {
            return;
        }
        log.info("Véhicule {} en panne : annulation de ses contrats en attente", event.getVehiculeIdentifier());
        this.contratsService.getAllByVehicule(event.getVehiculeIdentifier())
                .stream()
                .filter(contrat -> contrat.getEtat() == EtatContratEnum.EN_ATTENTE)
                .forEach(this.contratsService::annuler);
    }
}