package com.wgt.imt.architecture.business.contrats.validators;

import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.clients.ClientsBddService;
import lombok.AllArgsConstructor;

/**
 * Validateur de l'existence du client d'un contrat.
 * Vérifie que le client référencé par le contrat existe en base de données.
 */
@AllArgsConstructor
public class ContratClientExistValidatorStep extends AbstractValidatorStep<Contrat> {
    /**
     * Service d'accès à la base de données pour les clients
     */
    protected ClientsBddService service;

    /**
     * Vérifie que le client du contrat existe.
     *
     * @param toValidate le contrat à valider
     * @throws NotFoundValidationException si le client n'existe pas
     */
    @Override
    public void check(final Contrat toValidate) throws NotFoundValidationException {
        if (!this.service.exist(toValidate.getClientIdentifier())) {
            throw new NotFoundValidationException(String.format("Le client %s n'existe pas", toValidate.getClientIdentifier()));
        }
    }

}