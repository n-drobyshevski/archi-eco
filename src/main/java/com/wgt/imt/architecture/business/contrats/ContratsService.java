package com.wgt.imt.architecture.business.contrats;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.*;

/**
 * Service métier de gestion des contrats de location.
 * Réalise les opérations sans contrôle : la validation est faite par ContratsServiceValidator.
 */
@Log4j2
@Service
@AllArgsConstructor
public class ContratsService {
    /**
     * Service d'accès à la base de données pour les contrats
     */
    protected ContratsBddService service;

    /**
     * Horloge de l'application, pour dater le retour des véhicules
     */
    protected Clock clock;

    /**
     * Récupère tous les contrats.
     *
     * @return une collection de tous les contrats
     */
    public Collection<Contrat> getAll() {
        log.info("Récupération de tous les contrats");
        return Objects.requireNonNullElse(this.service.getAll(), Collections.emptySet());
    }

    /**
     * Récupère un contrat par son identifiant.
     *
     * @param identifier l'identifiant du contrat
     * @return un Optional contenant le contrat s'il existe, Optional.empty() sinon
     */
    public Optional<Contrat> getOne(final UUID identifier) {
        log.info("Récupération du contrat avec l'identifiant : {}", identifier);
        return this.service.get(identifier);
    }

    /**
     * Crée un nouveau contrat.
     *
     * @param newContrat le contrat à créer
     * @return le contrat créé
     */
    public Contrat create(final Contrat newContrat) {
        log.info("Création d'un nouveau contrat : {}", newContrat);
        return this.service.save(newContrat);
    }

    /**
     * Démarre un contrat : le véhicule part chez le client.
     *
     * @param contrat le contrat à démarrer
     * @return le contrat passé en cours
     */
    public Contrat demarrer(final Contrat contrat) {
        log.info("Démarrage du contrat : {}", contrat.getIdentifier());
        return this.service.save(contrat.toBuilder()
                .etat(EtatContratEnum.EN_COURS)
                .build());
    }

    /**
     * Termine un contrat : le véhicule est rendu aujourd'hui.
     *
     * @param contrat le contrat à terminer
     * @return le contrat terminé, avec sa date de retour
     */
    public Contrat terminer(final Contrat contrat) {
        log.info("Fin du contrat : {}", contrat.getIdentifier());
        return this.service.save(contrat.toBuilder()
                .etat(EtatContratEnum.TERMINE)
                .returnDate(LocalDate.now(this.clock))
                .build());
    }

    /**
     * Annule un contrat.
     *
     * @param contrat le contrat à annuler
     * @return le contrat annulé
     */
    public Contrat annuler(final Contrat contrat) {
        log.info("Annulation du contrat : {}", contrat.getIdentifier());
        return this.service.save(contrat.toBuilder()
                .etat(EtatContratEnum.ANNULE)
                .build());
    }
}