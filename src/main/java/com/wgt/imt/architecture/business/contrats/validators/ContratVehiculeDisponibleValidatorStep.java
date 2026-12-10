package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import lombok.AllArgsConstructor;

/**
 * Validateur du véhicule au démarrage d'un contrat.
 * Le véhicule doit être disponible pour être remis au client.
 */
@AllArgsConstructor
public class ContratVehiculeDisponibleValidatorStep extends AbstractValidatorStep<Contrat> {
    /**
     * Service d'accès à la base de données pour les véhicules
     */
    protected VehiculesBddService service;

    /**
     * Vérifie que le véhicule du contrat est disponible.
     *
     * @param toValidate le contrat à valider
     * @throws ConflictValidationException si le véhicule n'est pas disponible
     */
    @Override
    public void check(final Contrat toValidate) throws ConflictValidationException {
        final EtatVehiculeEnum etat = this.service.get(toValidate.getVehiculeIdentifier())
                .map(Vehicule::getEtat)
                .orElse(EtatVehiculeEnum.INCONNU);
        if (etat != EtatVehiculeEnum.DISPONIBLE) {
            throw new ConflictValidationException(String.format("Le véhicule %s n'est pas disponible (%s)", toValidate.getVehiculeIdentifier(), etat));
        }
    }

}
