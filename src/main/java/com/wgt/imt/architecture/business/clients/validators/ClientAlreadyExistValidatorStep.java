package com.wgt.imt.architecture.business.clients.validators;

import com.wgt.imt.architecture.business.clients.model.Client;
import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.infrastructures.bdd.clients.ClientsBddService;
import lombok.AllArgsConstructor;

import java.util.Collections;
import java.util.Objects;

/**
 * Validateur pour l'unicité d'un client.
 * Vérifie qu'un autre client avec le même nom, prénom et date de naissance n'existe pas déjà.
 */
@AllArgsConstructor
public class ClientAlreadyExistValidatorStep extends AbstractValidatorStep<Client> {
    /**
     * Service d'accès à la base de données pour les clients
     */
    protected ClientsBddService service;

    /**
     * Vérifie qu'aucun client avec les mêmes caractéristiques n'existe déjà.
     *
     * @param toValidate le client à valider
     * @throws ConflictValidationException si un client similaire existe déjà
     */
    @Override
    public void check(final Client toValidate) throws ConflictValidationException {
        if(Objects.requireNonNullElse(this.service.getAll(), Collections.<Client>emptySet()).stream().anyMatch(alreadySaved -> this.isSameThing(toValidate, alreadySaved))) {
            throw new ConflictValidationException(String.format("Un client ayant ses infos existe déjà : lastname : %s, firstname : %s, birthdate : %s", toValidate.getLastname(), toValidate.getFirstname(), toValidate.getBirthdate()));
        }
    }

    /**
     * Détermine si deux clients distincts ont la même identité.
     *
     * @param input        le client à vérifier
     * @param alreadySaved le client existant
     * @return true si c'est un doublon, false sinon
     */
    private boolean isSameThing(final Client input, final Client alreadySaved) {
        return !alreadySaved.getIdentifier().equals(input.getIdentifier())
                && alreadySaved.getLastname().equalsIgnoreCase(input.getLastname())
                && alreadySaved.getFirstname().equalsIgnoreCase(input.getFirstname())
                && Objects.equals(alreadySaved.getBirthdate(), input.getBirthdate());
    }
}
