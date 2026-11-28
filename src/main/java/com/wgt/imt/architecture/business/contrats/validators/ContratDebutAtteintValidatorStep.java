package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import lombok.AllArgsConstructor;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Validateur du démarrage d'un contrat.
 * Un contrat ne peut démarrer qu'à partir de sa date de début.
 */
@AllArgsConstructor
public class ContratDebutAtteintValidatorStep extends AbstractValidatorStep<Contrat> {
    /**
     * Horloge de l'application, pour connaître la date du jour
     */
    protected Clock clock;

    /**
     * Vérifie que la date de début du contrat est atteinte.
     *
     * @param toValidate le contrat à démarrer
     * @throws ConflictValidationException si la date de début est dans le futur
     */
    @Override
    public void check(final Contrat toValidate) throws ConflictValidationException {
        final LocalDate today = LocalDate.now(this.clock);
        if (toValidate.getStartDate().isAfter(today)) {
            throw new ConflictValidationException(String.format("Le contrat ne peut pas démarrer avant le %s", toValidate.getStartDate()));
        }
    }
}
