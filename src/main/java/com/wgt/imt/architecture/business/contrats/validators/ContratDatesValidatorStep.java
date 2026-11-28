package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import lombok.AllArgsConstructor;

import java.time.Clock;
import java.time.LocalDate;

@AllArgsConstructor
public class ContratDatesValidatorStep extends AbstractValidatorStep<Contrat> {
    /**
     * Horloge de l'application, pour connaître la date du jour
     */
    protected Clock clock;

    @Override
    public void check(final Contrat toValidate) throws ConstraintValidationException {
        final LocalDate today = LocalDate.now(this.clock);
        if (toValidate.getStartDate().isBefore(today)) {
            throw new ConstraintValidationException(String.format("La date de début %s ne peut pas être dans le passé", toValidate.getStartDate()));
        }
        if (toValidate.getEndDate().isBefore(toValidate.getStartDate())) {
            throw new ConstraintValidationException(String.format("La date de fin %s ne peut pas être avant la date de début %s", toValidate.getEndDate(), toValidate.getStartDate()));
        }
    }
}