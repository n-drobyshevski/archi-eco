package com.wgt.imt.architecture.business.clients.validators;

import com.wgt.imt.architecture.business.clients.model.Client;
import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import lombok.AllArgsConstructor;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Validateur de la majorité d'un client.
 * Vérifie que le client a au moins 18 ans à la date du jour.
 */
@AllArgsConstructor
public class ClientMajeurValidatorStep extends AbstractValidatorStep<Client> {
    /**
     * Âge minimum pour louer un véhicule
     */
    private static final int AGE_MAJORITE = 18;

    /**
     * Horloge de l'application, pour connaître la date du jour
     */
    protected Clock clock;

    /**
     * Vérifie que le client est majeur.
     *
     * @param toValidate le client à valider
     * @throws ConstraintValidationException si le client a moins de 18 ans
     */
    @Override
    public void check(final Client toValidate) throws ConstraintValidationException {
        final LocalDate today = LocalDate.now(this.clock);
        if (toValidate.getBirthdate().plusYears(AGE_MAJORITE).isAfter(today)) {
            throw new ConstraintValidationException(String.format("Le client doit avoir au moins %d ans, il est né le %s", AGE_MAJORITE, toValidate.getBirthdate()));
        }
    }
}
