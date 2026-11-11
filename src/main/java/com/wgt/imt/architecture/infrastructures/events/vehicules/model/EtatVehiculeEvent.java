package com.wgt.imt.architecture.infrastructures.events.vehicules.model;

import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;
import java.util.UUID;

/**
 * Événement publié après un changement d'état d'un véhicule (ex : déclaration de panne).
 * Contient les informations utiles aux écouteurs, notamment pour annuler les contrats en attente.
 */
@Getter
@EqualsAndHashCode(callSuper = false)
@ToString
public class EtatVehiculeEvent extends ApplicationEvent {

    @Serial
    private static final long serialVersionUID = 3127460955185318642L;

    /**
     * Identifiant du véhicule dont l'état a changé
     */
    private final UUID vehiculeIdentifier;

    /**
     * Nouvel état du véhicule
     */
    private final EtatVehiculeEnum etat;

    /**
     * Description du changement d'état
     */
    private final String message;

    /**
     * Constructeur de l'événement.
     *
     * @param source             la source de l'événement (généralement le publisher)
     * @param vehiculeIdentifier l'identifiant du véhicule
     * @param etat               le nouvel état du véhicule
     * @param message            description du changement d'état
     */
    public EtatVehiculeEvent(
            final Object source,
            final UUID vehiculeIdentifier,
            final EtatVehiculeEnum etat,
            final String message
    ) {
        super(source);
        this.vehiculeIdentifier = vehiculeIdentifier;
        this.etat = etat;
        this.message = message;
    }
}
