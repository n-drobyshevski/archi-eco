package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import lombok.AllArgsConstructor;

/**
 * Validateur des changements d'état d'un contrat (pattern State).
 * Vérifie que la transition entre l'état enregistré et le nouvel état est autorisée.
 */
@AllArgsConstructor
public class ContratTransitionEtatValidatorStep extends AbstractValidatorStep<Contrat> {
    /**
     * Service d'accès à la base de données pour les contrats
     */
    protected ContratsBddService service;

    /**
     * Vérifie que le contrat peut passer de son état actuel au nouvel état.
     *
     * @param toValidate le contrat avec son nouvel état
     * @throws NotFoundValidationException si le contrat n'existe pas
     * @throws ConflictValidationException si la transition est interdite
     */
    @Override
    public void check(final Contrat toValidate) throws NotFoundValidationException, ConflictValidationException {
        final EtatContratEnum etatActuel = this.service.get(toValidate.getIdentifier())
                .map(Contrat::getEtat)
                .orElseThrow(() -> new NotFoundValidationException(String.format("Le contrat %s n'existe pas", toValidate.getIdentifier())));
        if (!etatActuel.peutPasserA(toValidate.getEtat())) {
            throw new ConflictValidationException(String.format("Le contrat ne peut pas passer de l'état %s à l'état %s", etatActuel, toValidate.getEtat()));
        }
    }
}