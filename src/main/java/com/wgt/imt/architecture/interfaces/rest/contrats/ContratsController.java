package com.wgt.imt.architecture.interfaces.rest.contrats;

import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.contrats.ContratsServiceValidator;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.interfaces.rest.contrats.model.input.ContratInput;
import com.wgt.imt.architecture.interfaces.rest.contrats.model.output.ContratOutput;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.UUID;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * Contrôleur REST pour la gestion des contrats de location.
 * Expose la création, la consultation et les actions du cycle de vie d'un contrat.
 */
@RestController
@AllArgsConstructor
@RequestMapping("api/imt/v1/contrats")
public class ContratsController {
    /**
     * Service de validation et gestion des contrats
     */
    private final ContratsServiceValidator service;

    /**
     * Récupère tous les contrats.
     *
     * @return une collection de ContratOutput représentant tous les contrats
     */
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Collection<ContratOutput> getAll() {
        return Objects.requireNonNullElse(this.service.getAll(), Collections.<Contrat>emptySet()).stream()
                .map(ContratOutput::from)
                .collect(Collectors.toSet());
    }

    /**
     * Crée un nouveau contrat, en attente.
     *
     * @param contrat les informations du contrat à créer
     * @return le contrat créé avec son identifiant généré
     */
    @ResponseStatus(value = HttpStatus.CREATED)
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ContratOutput create(@RequestBody final ContratInput contrat) {
        return ContratOutput.from(
                this.service.create(
                        ContratInput.convert(contrat)
                )
        );
    }

    /**
     * Récupère un contrat spécifique par son identifiant.
     *
     * @param identifier l'identifiant du contrat au format String
     * @return le contrat correspondant
     */
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(value = "/{idContrat}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ContratOutput getOne(@PathVariable("idContrat") final String identifier) throws NotFoundValidationException {
        return ContratOutput.from(this.find(identifier));
    }

    /**
     * Démarre un contrat : le véhicule part chez le client.
     *
     * @param identifier l'identifiant du contrat au format String
     * @return le contrat passé en cours
     */
    @ResponseStatus(value = HttpStatus.OK)
    @PostMapping(value = "/{idContrat}/demarrer", produces = MediaType.APPLICATION_JSON_VALUE)
    public ContratOutput demarrer(@PathVariable("idContrat") final String identifier) throws NotFoundValidationException {
        return this.executerAction(identifier, this.service::demarrer);
    }

    /**
     * Termine un contrat : le véhicule est rendu.
     *
     * @param identifier l'identifiant du contrat au format String
     * @return le contrat terminé
     */
    @ResponseStatus(value = HttpStatus.OK)
    @PostMapping(value = "/{idContrat}/terminer", produces = MediaType.APPLICATION_JSON_VALUE)
    public ContratOutput terminer(@PathVariable("idContrat") final String identifier) throws NotFoundValidationException {
        return this.executerAction(identifier, this.service::terminer);
    }

    /**
     * Annule un contrat en attente.
     *
     * @param identifier l'identifiant du contrat au format String
     * @return le contrat annulé
     */
    @ResponseStatus(value = HttpStatus.OK)
    @PostMapping(value = "/{idContrat}/annuler", produces = MediaType.APPLICATION_JSON_VALUE)
    public ContratOutput annuler(@PathVariable("idContrat") final String identifier) throws NotFoundValidationException {
        return this.executerAction(identifier, this.service::annuler);
    }

    /**
     * Applique une action du cycle de vie à un contrat existant.
     *
     * @param identifier l'identifiant du contrat au format String
     * @param action     l'action du service à appliquer
     * @return le contrat après l'action
     */
    private ContratOutput executerAction(final String identifier, final UnaryOperator<Contrat> action) throws NotFoundValidationException {
        final Contrat trouve = this.find(identifier);
        final Contrat modifie = action.apply(trouve);
        return ContratOutput.from(modifie);
    }

    /**
     * Recherche un contrat par son identifiant.
     *
     * @param identifier l'identifiant du contrat au format String
     * @return le contrat trouvé
     * @throws NotFoundValidationException si aucun contrat ne correspond
     */
    private Contrat find(final String identifier) throws NotFoundValidationException {
        return this.service.getOne(UUID.fromString(identifier))
                .orElseThrow(() -> new NotFoundValidationException(String.format("Le contrat d'identifiant %s n'a pas été trouvé.", identifier)));
    }
}