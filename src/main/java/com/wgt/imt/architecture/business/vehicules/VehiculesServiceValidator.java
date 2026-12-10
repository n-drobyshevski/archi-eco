package com.wgt.imt.architecture.business.vehicules;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.common.validators.ConstraintValidatorStep;
import com.wgt.imt.architecture.business.vehicules.annotations.EtatVehiculeObserver;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.business.vehicules.validators.VehiculeAlreadyExistValidatorStep;
import com.wgt.imt.architecture.business.vehicules.validators.VehiculeEtatValidatorStep;
import com.wgt.imt.architecture.business.vehicules.validators.VehiculeSansContratActifValidatorStep;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service métier de gestion des véhicules avec validation.
 * Étend VehiculesService en ajoutant les validations métier avant chaque opération.
 * Utilise le pattern Chain of Responsibility pour enchaîner les validations.
 */
@Log4j2
@Service
public class VehiculesServiceValidator extends VehiculesService {
    /**
     * Service d'accès à la base de données pour les contrats
     */
    protected ContratsBddService contratsService;

    /**
     * Constructeur du service de validation des véhicules.
     *
     * @param service         le service d'accès à la base de données pour les véhicules
     * @param contratsService le service d'accès à la base de données pour les contrats
     */
    public VehiculesServiceValidator(final VehiculesBddService service, final ContratsBddService contratsService) {
        super(service);
        this.contratsService = contratsService;
    }

    /**
     * Ajoute un véhicule au parc après validation.
     * Valide que :
     * - Les contraintes sur l'objet sont respectées
     * - L'immatriculation n'est pas déjà utilisée
     *
     * @param newVehicule le véhicule à créer
     * @return le véhicule créé
     * @throws ConstraintValidationException si les contraintes ne sont pas respectées
     * @throws ConflictValidationException   si l'immatriculation existe déjà
     */
    @Override
    public Vehicule create(final Vehicule newVehicule) {
        log.info("Validation du nouveau véhicule avant création : {}", newVehicule);
        new ConstraintValidatorStep<Vehicule>()
                .linkWith(new VehiculeAlreadyExistValidatorStep(this.service))
                .validate(newVehicule)
                .throwIfInvalid();

        return super.create(newVehicule);
    }

    /**
     * Change l'état d'un véhicule après validation.
     * Valide que le nouvel état est DISPONIBLE ou EN_PANNE, et que le changement est autorisé.
     *
     * @param vehicule le véhicule à modifier
     * @param etat     le nouvel état du véhicule
     * @return le véhicule avec son nouvel état
     * @throws ConstraintValidationException si l'état demandé n'est pas acceptable
     * @throws ConflictValidationException   si le changement d'état est interdit
     */
    @Override
    @EtatVehiculeObserver(message = "Changement d'état du véhicule")
    public Vehicule changerEtat(final Vehicule vehicule, final EtatVehiculeEnum etat) {
        log.info("Validation du changement d'état du véhicule {} vers {}", vehicule.getIdentifier(), etat);
        new VehiculeEtatValidatorStep(this.service)
                .validate(vehicule.toBuilder().etat(etat).build())
                .throwIfInvalid();

        return super.changerEtat(vehicule, etat);
    }

    /**
     * Supprime un véhicule après validation.
     * Valide que le véhicule existe et qu'aucun contrat actif ne l'utilise.
     *
     * @param identifier l'identifiant du véhicule à supprimer
     * @throws NotFoundValidationException si le véhicule n'existe pas
     * @throws ConflictValidationException si le véhicule a un contrat en attente, en cours ou en retard
     */
    @Override
    public void delete(final UUID identifier) {
        log.info("Validation du véhicule {} avant suppression", identifier);
        final Vehicule vehicule = this.service.get(identifier)
                .orElseThrow(() -> new NotFoundValidationException(String.format("Le véhicule %s n'existe pas", identifier)));
        new VehiculeSansContratActifValidatorStep(this.contratsService)
                .validate(vehicule)
                .throwIfInvalid();

        super.delete(identifier);
    }
}
