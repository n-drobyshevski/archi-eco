package com.wgt.imt.architecture.business.contrats;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.common.validators.ConstraintValidatorStep;
import com.wgt.imt.architecture.business.contrats.annotations.EtatContratObserver;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.business.contrats.validators.*;
import com.wgt.imt.architecture.infrastructures.bdd.clients.ClientsBddService;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.time.Clock;

/**
 * Service métier de gestion des contrats avec validation.
 * Étend ContratsService en ajoutant les validations métier avant chaque opération.
 * Utilise le pattern Chain of Responsibility : chaque opération assemble sa propre chaîne de validateurs.
 */
@Log4j2
@Service
public class ContratsServiceValidator extends ContratsService {
    /**
     * Service d'accès à la base de données pour les clients
     */
    protected ClientsBddService clientsService;
    /**
     * Service d'accès à la base de données pour les véhicules
     */
    protected VehiculesBddService vehiculesService;

    /**
     * Constructeur du service de validation des contrats.
     *
     * @param service          le service d'accès à la base de données pour les contrats
     * @param clientsService   le service d'accès à la base de données pour les clients
     * @param vehiculesService le service d'accès à la base de données pour les véhicules
     * @param clock            l'horloge de l'application
     */
    public ContratsServiceValidator(final ContratsBddService service, final ClientsBddService clientsService,
                                    final VehiculesBddService vehiculesService, final Clock clock) {
        super(service, clock);
        this.clientsService = clientsService;
        this.vehiculesService = vehiculesService;
    }

    /**
     * Crée un nouveau contrat après validation.
     * Valide que :
     * - Les contraintes sur l'objet sont respectées
     * - La période est cohérente et ne commence pas dans le passé
     * - Le client et le véhicule existent
     * - Le véhicule n'est pas en panne
     * - Le véhicule n'est pas déjà loué sur la période
     *
     * @param newContrat le nouveau contrat à créer
     * @return le contrat créé
     * @throws ConstraintValidationException si les contraintes ou les dates ne sont pas respectées
     * @throws NotFoundValidationException   si le client ou le véhicule n'existe pas
     * @throws ConflictValidationException   si le véhicule est en panne ou si la période chevauche un autre contrat
     */
    @Override
    public Contrat create(final Contrat newContrat) {
        log.info("Validation du nouveau contrat avant création : {}", newContrat);
        new ConstraintValidatorStep<Contrat>()
                .linkWith(new ContratDatesValidatorStep(this.clock))
                .linkWith(new ContratClientExistValidatorStep(this.clientsService))
                .linkWith(new ContratVehiculeExistValidatorStep(this.vehiculesService))
                .linkWith(new ContratVehiculeLouableValidatorStep(this.vehiculesService))
                .linkWith(new ContratChevauchementValidatorStep(this.service))
                .validate(newContrat)
                .throwIfInvalid();

        return super.create(newContrat);
    }

    /**
     * Démarre un contrat après validation.
     * Valide que :
     * - Le contrat peut passer à l'état EN_COURS
     * - La date de début est atteinte
     * - Le véhicule est disponible
     *
     * @param contrat le contrat à démarrer
     * @return le contrat passé en cours
     * @throws ConflictValidationException si la transition est interdite, si la date de début n'est pas atteinte
     *                                     ou si le véhicule n'est pas disponible
     */
    @Override
    @EtatContratObserver(message = "Démarrage du contrat")
    public Contrat demarrer(final Contrat contrat) {
        log.info("Validation du contrat avant démarrage : {}", contrat.getIdentifier());
        final Contrat demande = contrat.toBuilder().etat(EtatContratEnum.EN_COURS).build();
        new ContratTransitionEtatValidatorStep(this.service)
                .linkWith(new ContratDebutAtteintValidatorStep(this.clock))
                .linkWith(new ContratVehiculeDisponibleValidatorStep(this.vehiculesService))
                .validate(demande)
                .throwIfInvalid();

        return super.demarrer(contrat);
    }

    /**
     * Termine un contrat après validation.
     * Valide que le contrat peut passer à l'état TERMINE.
     *
     * @param contrat le contrat à terminer
     * @return le contrat terminé
     * @throws ConflictValidationException si la transition est interdite
     */
    @Override
    @EtatContratObserver(message = "Fin du contrat")
    public Contrat terminer(final Contrat contrat) {
        log.info("Validation du contrat avant fin : {}", contrat.getIdentifier());
        final Contrat demande = contrat.toBuilder().etat(EtatContratEnum.TERMINE).build();
        new ContratTransitionEtatValidatorStep(this.service)
                .validate(demande)
                .throwIfInvalid();

        return super.terminer(contrat);
    }

    /**
     * Annule un contrat après validation.
     * Valide que le contrat peut passer à l'état ANNULE.
     *
     * @param contrat le contrat à annuler
     * @return le contrat annulé
     * @throws ConflictValidationException si la transition est interdite
     */
    @Override
    @EtatContratObserver(message = "Annulation du contrat")
    public Contrat annuler(final Contrat contrat) {
        log.info("Validation du contrat avant annulation : {}", contrat.getIdentifier());
        final Contrat demande = contrat.toBuilder().etat(EtatContratEnum.ANNULE).build();
        new ContratTransitionEtatValidatorStep(this.service)
                .validate(demande)
                .throwIfInvalid();

        return super.annuler(contrat);
    }
}
