package com.wgt.imt.architecture.business.clients.validators;

import com.wgt.imt.architecture.business.clients.model.Client;
import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.common.validators.AbstractValidatorStep;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import lombok.AllArgsConstructor;

import java.util.Set;

/**
 * Validateur de la suppression d'un client.
 * Vérifie qu'aucun contrat en attente, en cours ou en retard ne concerne le client.
 */
@AllArgsConstructor
public class ClientSansContratActifValidatorStep extends AbstractValidatorStep<Client> {
    /**
     * États d'un contrat qui empêchent de supprimer son client
     */
    private static final Set<EtatContratEnum> ETATS_ACTIFS = Set.of(EtatContratEnum.EN_ATTENTE, EtatContratEnum.EN_COURS, EtatContratEnum.EN_RETARD);

    /**
     * Service d'accès à la base de données pour les contrats
     */
    protected ContratsBddService service;

    /**
     * Vérifie que le client n'a aucun contrat actif.
     *
     * @param toValidate le client à supprimer
     * @throws ConflictValidationException si un contrat actif existe pour ce client
     */
    @Override
    public void check(final Client toValidate) throws ConflictValidationException {
        if (this.service.getAllByClient(toValidate.getIdentifier()).stream().anyMatch(contrat -> ETATS_ACTIFS.contains(contrat.getEtat()))) {
            throw new ConflictValidationException(String.format("Le client %s ne peut pas être supprimé : il a un contrat en attente, en cours ou en retard", toValidate.getIdentifier()));
        }
    }
}
