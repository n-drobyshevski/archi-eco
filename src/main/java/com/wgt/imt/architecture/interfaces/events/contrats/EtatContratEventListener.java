package com.wgt.imt.architecture.interfaces.events.contrats;

import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import com.wgt.imt.architecture.infrastructures.events.contrats.model.EtatContratEvent;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Écouteur des changements d'état d'un contrat : il met à jour l'état du véhicule concerné.
 * L'exécution est asynchrone pour ne pas bloquer le traitement principal.
 * Il écrit directement en base, sans passer par le service observé, pour ne pas publier un nouvel événement.
 */
@Log4j2
@Service
@AllArgsConstructor
public class EtatContratEventListener implements ApplicationListener<EtatContratEvent> {
    /**
     * Service d'accès à la base de données pour les véhicules
     */
    private final VehiculesBddService vehiculesBddService;

    /**
     * Passe le véhicule EN_LOCATION quand le contrat démarre,
     * puis DISPONIBLE quand le contrat se termine, seulement s'il était EN_LOCATION.
     *
     * @param event l'événement contenant le contrat et son nouvel état
     */
    @Async
    @Override
    public void onApplicationEvent(final EtatContratEvent event) {
        if (event.getEtat() == EtatContratEnum.EN_COURS) {
            final Vehicule vehicule = this.find(event);
            log.info("Le véhicule {} passe EN_LOCATION suite au démarrage du contrat {}", vehicule.getIdentifier(), event.getContratIdentifier());
            this.vehiculesBddService.save(vehicule.toBuilder().etat(EtatVehiculeEnum.EN_LOCATION).build());
        } else if (event.getEtat() == EtatContratEnum.TERMINE) {
            final Vehicule vehicule = this.find(event);
            if (vehicule.getEtat() == EtatVehiculeEnum.EN_LOCATION) {
                log.info("Le véhicule {} redevient DISPONIBLE suite à la fin du contrat {}", vehicule.getIdentifier(), event.getContratIdentifier());
                this.vehiculesBddService.save(vehicule.toBuilder().etat(EtatVehiculeEnum.DISPONIBLE).build());
            }
        }
    }

    /**
     * Recherche le véhicule du contrat dont l'état a changé.
     *
     * @param event l'événement contenant l'identifiant du véhicule
     * @return le véhicule trouvé
     * @throws NotFoundValidationException si le véhicule n'existe pas
     */
    private Vehicule find(final EtatContratEvent event) {
        return this.vehiculesBddService.get(event.getVehiculeIdentifier())
                .orElseThrow(() -> new NotFoundValidationException(String.format("Le véhicule %s n'existe pas", event.getVehiculeIdentifier())));
    }
}
