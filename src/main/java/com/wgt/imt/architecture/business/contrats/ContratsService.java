package com.wgt.imt.architecture.business.contrats;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.annotations.EtatContratObserver;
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
     * Récupère tous les contrats d'un véhicule.
     *
     * @param vehiculeIdentifier l'identifiant du véhicule
     * @return une collection des contrats du véhicule
     */
    public Collection<Contrat> getAllByVehicule(final UUID vehiculeIdentifier) {
        log.info("Récupération des contrats du véhicule : {}", vehiculeIdentifier);
        return Objects.requireNonNullElse(this.service.getAllByVehicule(vehiculeIdentifier), Collections.emptySet());
    }

    /**
     * Récupère tous les contrats dans un état donné.
     *
     * @param etat l'état recherché
     * @return une collection des contrats dans cet état
     */
    public Collection<Contrat> getAllByEtat(final EtatContratEnum etat) {
        log.info("Récupération des contrats dans l'état : {}", etat);
        return Objects.requireNonNullElse(this.service.getAllByEtat(etat), Collections.emptySet());
    }

    /**
     * Récupère les contrats en cours dont la date de fin est dépassée.
     * Le véhicule n'a pas été rendu à temps : ces contrats doivent passer en retard.
     *
     * @return une collection des contrats à déclarer en retard
     */
    public Collection<Contrat> getContratsADeclarerEnRetard() {
        final LocalDate today = LocalDate.now(this.clock);
        return this.getAllByEtat(EtatContratEnum.EN_COURS)
                   .stream()
                   .filter(contrat -> contrat.getEndDate().isBefore(today))
                   .toList();
    }

    /**
     * Récupère les contrats en attente qui ne peuvent pas démarrer à cause d'un retard.
     * Un contrat est bloqué si un autre contrat de son véhicule est en retard
     * et que sa propre date de début est atteinte.
     *
     * @return une collection des contrats à annuler
     */
    public Collection<Contrat> getContratsBloquesParUnRetard() {
        final LocalDate today = LocalDate.now(this.clock);
        return this.getAllByEtat(EtatContratEnum.EN_RETARD)
                   .stream()
                   .map(Contrat::getVehiculeIdentifier)
                   .distinct()
                   .flatMap(vehiculeIdentifier -> this.getAllByVehicule(vehiculeIdentifier).stream())
                   .filter(contrat -> contrat.getEtat() == EtatContratEnum.EN_ATTENTE)
                   .filter(contrat -> !contrat.getStartDate().isAfter(today))
                   .toList();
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
    @EtatContratObserver(message = "Démarrage du contrat")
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
    @EtatContratObserver(message = "Fin du contrat")
    public Contrat terminer(final Contrat contrat) {
        log.info("Fin du contrat : {}", contrat.getIdentifier());
        return this.service.save(contrat.toBuilder()
                .etat(EtatContratEnum.TERMINE)
                .returnDate(LocalDate.now(this.clock))
                .build());
    }

    /**
     * Passe un contrat en retard : la date de fin est dépassée sans retour du véhicule.
     *
     * @param contrat le contrat en retard
     * @return le contrat passé en retard
     */
    @EtatContratObserver(message = "Retard du contrat")
    public Contrat marquerEnRetard(final Contrat contrat) {
        log.info("Retard du contrat : {}", contrat.getIdentifier());
        return this.service.save(contrat.toBuilder()
                .etat(EtatContratEnum.EN_RETARD)
                .build());
    }

    /**
     * Annule un contrat.
     *
     * @param contrat le contrat à annuler
     * @return le contrat annulé
     */
    @EtatContratObserver(message = "Annulation du contrat")
    public Contrat annuler(final Contrat contrat) {
        log.info("Annulation du contrat : {}", contrat.getIdentifier());
        return this.service.save(contrat.toBuilder()
                .etat(EtatContratEnum.ANNULE)
                .build());
    }
}
