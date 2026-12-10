package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import lombok.AllArgsConstructor;

/**
 * Validateur de l'existence du véhicule d'un contrat.
 * Vérifie que le véhicule référencé par le contrat existe en base de données.
 */
@AllArgsConstructor
public class ContratVehiculeExistValidatorStep extends AbstractValidatorStep<Contrat> {
    /**
     * Service d'accès à la base de données pour les véhicules
     */
    protected VehiculesBddService service;

    /**
     * Vérifie que le véhicule du contrat existe.
     *
     * @param toValidate le contrat à valider
     * @throws NotFoundValidationException si le véhicule n'existe pas
     */
    @Override
    public void check(final Contrat toValidate) throws NotFoundValidationException {
        if (!this.service.exist(toValidate.getVehiculeIdentifier())) {
            throw new NotFoundValidationException(String.format("Le véhicule %s n'existe pas", toValidate.getVehiculeIdentifier()));
        }
    }

}
