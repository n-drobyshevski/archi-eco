package com.wgt.imt.architecture.business.clients;

import com.wgt.imt.architecture.business.clients.model.Client;
import com.wgt.imt.architecture.business.clients.validators.ClientAlreadyExistValidatorStep;
import com.wgt.imt.architecture.business.clients.validators.ClientLicenseAlreadyUsedValidatorStep;
import com.wgt.imt.architecture.business.clients.validators.ClientMajeurValidatorStep;
import com.wgt.imt.architecture.business.clients.validators.ClientSansContratActifValidatorStep;
import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.validators.ConstraintValidatorStep;
import com.wgt.imt.architecture.infrastructures.bdd.clients.ClientsBddService;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.UUID;

/**
 * Service métier de gestion des clients avec validation.
 * Étend ClientsService en ajoutant des validations métier avant les opérations de création et modification.
 * Utilise le pattern Chain of Responsibility pour enchaîner les validations.
 */
@Log4j2
@Service
public class ClientsServiceValidator extends ClientsService {
    /**
     * Service d'accès à la base de données pour les contrats
     */
    protected ContratsBddService contratsService;

    /**
     * Horloge de l'application, pour calculer l'âge des clients
     */
    protected Clock clock;

    /**
     * Constructeur du service de validation des clients.
     *
     * @param service         le service d'accès à la base de données pour les clients
     * @param contratsService le service d'accès à la base de données pour les contrats
     * @param clock           l'horloge de l'application
     */
    public ClientsServiceValidator(final ClientsBddService service, final ContratsBddService contratsService, final Clock clock) {
        super(service);
        this.contratsService = contratsService;
        this.clock = clock;
    }

    /**
     * Crée un nouveau client après validation.
     * Valide que :
     * - Les contraintes sur l'objet sont respectées
     * - Le client est majeur
     * - Le client n'existe pas déjà
     * - Le numéro de permis n'est pas déjà utilisé
     *
     * @param newClient le nouveau client à créer
     * @return le client créé
     * @throws ConstraintValidationException si les contraintes ou la majorité ne sont pas respectées
     * @throws ConflictValidationException   si le client existe déjà ou si le permis est déjà utilisé
     */
    public Client create(final Client newClient) {
        log.info("Validation du nouveau client avant création : {}", newClient);
        new ConstraintValidatorStep<Client>()
                .linkWith(new ClientMajeurValidatorStep(this.clock))
                .linkWith(new ClientAlreadyExistValidatorStep(this.service))
                .linkWith(new ClientLicenseAlreadyUsedValidatorStep(this.service))
                .validate(newClient)
                .throwIfInvalid();

        return super.create(newClient);
    }

    /**
     * Met à jour un client existant après validation.
     * Valide que :
     * - Les contraintes sur l'objet sont respectées
     * - Le client est majeur
     * - Aucun autre client n'a la même identité ou le même numéro de permis
     *
     * @param updatedClient le client avec les informations mises à jour
     * @throws ConstraintValidationException si les contraintes ou la majorité ne sont pas respectées
     * @throws ConflictValidationException   si un autre client a la même identité ou le même permis
     */
    public void update(final Client updatedClient) {
        log.info("Validation du client avant mise à jour : {}", updatedClient);
        new ConstraintValidatorStep<Client>()
                .linkWith(new ClientMajeurValidatorStep(this.clock))
                .linkWith(new ClientAlreadyExistValidatorStep(this.service))
                .linkWith(new ClientLicenseAlreadyUsedValidatorStep(this.service))
                .validate(updatedClient)
                .throwIfInvalid();

        super.update(updatedClient);
    }

    /**
     * Supprime un client après validation.
     * Valide que le client existe et qu'aucun contrat actif ne le concerne.
     *
     * @param identifier l'identifiant du client à supprimer
     * @throws NotFoundValidationException si le client n'existe pas
     * @throws ConflictValidationException si le client a un contrat en attente, en cours ou en retard
     */
    @Override
    public void delete(final UUID identifier) {
        log.info("Validation du client {} avant suppression", identifier);
        final Client client = this.service.get(identifier)
                .orElseThrow(() -> new NotFoundValidationException(String.format("Le client %s n'existe pas", identifier)));
        new ClientSansContratActifValidatorStep(this.contratsService)
                .validate(client)
                .throwIfInvalid();

        super.delete(identifier);
    }
}
