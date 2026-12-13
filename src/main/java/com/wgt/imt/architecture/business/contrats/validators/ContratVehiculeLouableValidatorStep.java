package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import lombok.AllArgsConstructor;

/**
 * Validateur du véhicule à la création d'un contrat.
 * Un véhicule en panne ne peut pas être loué.
 */
@AllArgsConstructor
public class ContratVehiculeLouableValidatorStep extends AbstractValidatorStep<Contrat> {
    /**
     * Service d'accès à la base de données pour les véhicules
     */
    protected VehiculesBddService service;

    /**
     * Vérifie que le véhicule du contrat n'est pas en panne.
     *
     * @param toValidate le contrat à valider
     * @throws ConflictValidationException si le véhicule est en panne
     */
    @Override
    public void check(final Contrat toValidate) throws ConflictValidationException {
        final boolean enPanne = this.service.get(toValidate.getVehiculeIdentifier())
                .map(vehicule -> vehicule.getEtat() == EtatVehiculeEnum.EN_PANNE)
                .orElse(false);
        if (enPanne) {
            throw new ConflictValidationException(String.format("Le véhicule %s est en panne", toValidate.getVehiculeIdentifier()));
        }
    }

}
