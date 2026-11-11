package com.wgt.imt.architecture.infrastructures.events.contrats.model;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;
import java.util.UUID;

/**
 * Événement publié après un changement d'état d'un contrat (démarrage, fin, retard, annulation).
 * Contient les informations utiles aux écouteurs, notamment pour mettre à jour l'état du véhicule loué.
 */
@Getter
@EqualsAndHashCode(callSuper = false)
@ToString
public class EtatContratEvent extends ApplicationEvent {

    @Serial
    private static final long serialVersionUID = -2286031575463170914L;

    /**
     * Identifiant du contrat dont l'état a changé
     */
    private final UUID contratIdentifier;

    /**
     * Identifiant du client lié au contrat
     */
    private final UUID clientIdentifier;

    /**
     * Identifiant du véhicule lié au contrat
     */
    private final UUID vehiculeIdentifier;

    /**
     * Nouvel état du contrat
     */
    private final EtatContratEnum etat;

    /**
     * Description du changement d'état
     */
    private final String message;

    /**
     * Constructeur de l'événement.
     *
     * @param source             la source de l'événement (généralement le publisher)
     * @param contratIdentifier  l'identifiant du contrat
     * @param clientIdentifier   l'identifiant du client
     * @param vehiculeIdentifier l'identifiant du véhicule
     * @param etat               le nouvel état du contrat
     * @param message            description du changement d'état
     */
    public EtatContratEvent(
            final Object source,
            final UUID contratIdentifier,
            final UUID clientIdentifier,
            final UUID vehiculeIdentifier,
            final EtatContratEnum etat,
            final String message
    ) {
        super(source);
        this.contratIdentifier = contratIdentifier;
        this.clientIdentifier = clientIdentifier;
        this.vehiculeIdentifier = vehiculeIdentifier;
        this.etat = etat;
        this.message = message;
    }
}
