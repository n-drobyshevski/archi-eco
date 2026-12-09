package com.wgt.imt.architecture.business.clients.validators;

import com.wgt.imt.architecture.business.clients.model.Client;
import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.infrastructures.bdd.clients.ClientsBddService;
import lombok.AllArgsConstructor;

/**
 * Validateur de l'unicité du numéro de permis.
 * Vérifie qu'aucun autre client n'a déjà le même numéro de permis.
 */
@AllArgsConstructor
public class ClientLicenseAlreadyUsedValidatorStep extends AbstractValidatorStep<Client> {
    /**
     * Service d'accès à la base de données pour les clients
     */
    protected ClientsBddService service;

    /**
     * Vérifie que le numéro de permis n'est pas utilisé par un autre client.
     *
     * @param toValidate le client à valider
     * @throws ConflictValidationException si un autre client a déjà ce numéro de permis
     */
    @Override
    public void check(final Client toValidate) throws ConflictValidationException {
        if (this.service.getAll().stream().anyMatch(alreadySaved -> this.isOtherClientWithSameLicense(toValidate, alreadySaved))) {
            throw new ConflictValidationException(String.format("Un autre client a déjà le numéro de permis %s", toValidate.getLicenseNumber()));
        }
    }

    /**
     * Détermine si un autre client a le même numéro de permis.
     *
     * @param input        le client à valider
     * @param alreadySaved le client déjà enregistré
     * @return true si le permis est déjà pris, false sinon
     */
    private boolean isOtherClientWithSameLicense(final Client input, final Client alreadySaved) {
        return !alreadySaved.getIdentifier().equals(input.getIdentifier())
                && alreadySaved.getLicenseNumber().equals(input.getLicenseNumber());
    }
}
