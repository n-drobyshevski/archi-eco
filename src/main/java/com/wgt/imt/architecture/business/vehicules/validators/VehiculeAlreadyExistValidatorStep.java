package com.wgt.imt.architecture.business.vehicules.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import lombok.AllArgsConstructor;

/**
 * Validateur pour l'unicité d'un véhicule.
 * Vérifie qu'aucun véhicule du parc n'a déjà la même immatriculation.
 */
@AllArgsConstructor
public class VehiculeAlreadyExistValidatorStep extends AbstractValidatorStep<Vehicule> {
    /**
     * Service d'accès à la base de données pour les véhicules
     */
    protected VehiculesBddService service;

    /**
     * Vérifie que l'immatriculation du véhicule n'est pas déjà utilisée.
     *
     * @param toValidate le véhicule à valider
     * @throws ConflictValidationException si l'immatriculation existe déjà
     */
    @Override
    public void check(final Vehicule toValidate) throws ConflictValidationException {
        if (this.service.getAll().stream().anyMatch(alreadySaved -> alreadySaved.getRegistration().equals(toValidate.getRegistration()))) {
            throw new ConflictValidationException(String.format("Un véhicule ayant l'immatriculation %s existe déjà", toValidate.getRegistration()));
        }
    }
}
