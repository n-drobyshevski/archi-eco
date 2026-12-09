package com.wgt.imt.architecture.interfaces.rest.vehicules;

import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.vehicules.VehiculesServiceValidator;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.interfaces.rest.vehicules.model.input.VehiculeEtatInput;
import com.wgt.imt.architecture.interfaces.rest.vehicules.model.input.VehiculeInput;
import com.wgt.imt.architecture.interfaces.rest.vehicules.model.output.VehiculeOutput;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Contrôleur REST pour la gestion des véhicules du parc.
 * Point d'entrée : /api/imt/v1/vehicules
 */
@RestController
@AllArgsConstructor
@RequestMapping("api/imt/v1/vehicules")
public class VehiculesController {
    /**
     * Service de validation et gestion des véhicules
     */
    private final VehiculesServiceValidator service;

    /**
     * Récupère tous les véhicules du parc.
     *
     * @return une collection de VehiculeOutput représentant tous les véhicules
     */
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Collection<VehiculeOutput> getAll() {
        return this.service.getAll().stream()
                .map(VehiculeOutput::from)
                .collect(Collectors.toSet());
    }

    /**
     * Ajoute un véhicule au parc, disponible.
     *
     * @param vehicule les informations du véhicule à créer
     * @return le véhicule créé avec son identifiant généré
     */
    @ResponseStatus(value = HttpStatus.CREATED)
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public VehiculeOutput create(@RequestBody final VehiculeInput vehicule) {
        return VehiculeOutput.from(
                this.service.create(
                        VehiculeInput.convert(vehicule)
                )
        );
    }

    /**
     * Récupère un véhicule spécifique par son identifiant.
     *
     * @param identifier l'identifiant du véhicule au format String
     * @return le véhicule correspondant
     */
    @ResponseStatus(value = HttpStatus.OK)
    @GetMapping(value = "/{idVehicule}", produces = MediaType.APPLICATION_JSON_VALUE)
    public VehiculeOutput getOne(@PathVariable("idVehicule") final String identifier) throws NotFoundValidationException {
        return VehiculeOutput.from(this.find(identifier));
    }

    /**
     * Change l'état d'un véhicule : DISPONIBLE ou EN_PANNE uniquement.
     *
     * @param identifier l'identifiant du véhicule au format String
     * @param etat       le nouvel état demandé
     */
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @PatchMapping(value = "/{idVehicule}/etat", consumes = MediaType.APPLICATION_JSON_VALUE)
    public void changerEtat(@PathVariable("idVehicule") final String identifier, @RequestBody final VehiculeEtatInput etat) throws NotFoundValidationException {
        this.service.changerEtat(this.find(identifier), VehiculeEtatInput.convert(etat));
    }

    /**
     * Supprime un véhicule du parc.
     *
     * @param identifier l'identifiant du véhicule au format String
     */
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    @DeleteMapping(value = "/{idVehicule}")
    public void delete(@PathVariable("idVehicule") final String identifier) {
        this.service.delete(UUID.fromString(identifier));
    }

    /**
     * Recherche un véhicule par son identifiant.
     *
     * @param identifier l'identifiant du véhicule au format String
     * @return le véhicule trouvé
     * @throws NotFoundValidationException si aucun véhicule ne correspond
     */
    private Vehicule find(final String identifier) throws NotFoundValidationException {
        return this.service.getOne(UUID.fromString(identifier))
                .orElseThrow(() -> new NotFoundValidationException(String.format("Le véhicule d'identifiant %s n'a pas été trouvé.", identifier)));
    }
}
