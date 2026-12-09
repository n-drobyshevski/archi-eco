package com.wgt.imt.architecture.business.vehicules.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.VehiculesBddService;
import lombok.AllArgsConstructor;

/**
 * Validateur des changements d'état d'un véhicule.
 * Seuls DISPONIBLE et EN_PANNE peuvent être demandés, EN_LOCATION est réservé aux contrats.
 */
@AllArgsConstructor
public class VehiculeEtatValidatorStep extends AbstractValidatorStep<Vehicule> {
    /**
     * Service d'accès à la base de données pour les véhicules
     */
    protected VehiculesBddService service;

    /**
     * Vérifie que le véhicule peut passer de son état actuel au nouvel état.
     *
     * @param toValidate le véhicule avec son nouvel état
     * @throws ConstraintValidationException si le nouvel état n'est ni DISPONIBLE ni EN_PANNE
     * @throws NotFoundValidationException   si le véhicule n'existe pas
     * @throws ConflictValidationException   si le véhicule est en location et qu'on veut le remettre à disposition
     */
    @Override
    public void check(final Vehicule toValidate) throws ConstraintValidationException, NotFoundValidationException, ConflictValidationException {
        final EtatVehiculeEnum nouvelEtat = toValidate.getEtat();
        if (nouvelEtat != EtatVehiculeEnum.DISPONIBLE && nouvelEtat != EtatVehiculeEnum.EN_PANNE) {
            throw new ConstraintValidationException("L'état demandé doit être DISPONIBLE ou EN_PANNE");
        }

        final EtatVehiculeEnum etatActuel = this.service.get(toValidate.getIdentifier())
                .map(Vehicule::getEtat)
                .orElseThrow(() -> new NotFoundValidationException(String.format("Le véhicule %s n'existe pas", toValidate.getIdentifier())));
        if (etatActuel == EtatVehiculeEnum.EN_LOCATION && nouvelEtat == EtatVehiculeEnum.DISPONIBLE) {
            throw new ConflictValidationException("Un véhicule en location ne peut pas être remis à disposition");
        }
    }
}
