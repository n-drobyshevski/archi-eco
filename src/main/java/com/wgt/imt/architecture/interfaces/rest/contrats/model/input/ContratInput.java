package com.wgt.imt.architecture.interfaces.rest.contrats.model.input;

import com.wgt.imt.architecture.business.common.utils.DateImtUtils;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.interfaces.rest.common.model.input.AbstractInput;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serial;
import java.util.Objects;
import java.util.UUID;

/**
 * Classe dédiée à la création d'un contrat via l'API REST.
 *
 * Ces attributs sont faiblement typés pour permettre une validation et un traitement ultérieur dans la couche de service.
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString
public class ContratInput extends AbstractInput {

    /**
     * Convertit un ContratInput en un objet Contrat.
     * Un contrat est toujours créé en attente : l'état n'est pas saisi par le client de l'API.
     *
     * @param input : L'objet ContratInput contenant les valeurs à convertir.
     * @return Un nouvel objet Contrat avec les valeurs fournies.
     */
    public static Contrat convert(final ContratInput input) {
        return Contrat.builder()
                .identifier(UUID.randomUUID())
                .clientIdentifier(uuidOrNull(input.getClientIdentifier()))
                .vehiculeIdentifier(uuidOrNull(input.getVehiculeIdentifier()))
                .startDate(DateImtUtils.parseOrNull(input.getStartDate()))
                .endDate(DateImtUtils.parseOrNull(input.getEndDate()))
                .build();
    }

    /**
     * Convertit une chaîne en UUID.
     * Une valeur absente ou mal formée donne null, c'est ensuite la validation des contraintes qui rejette l'objet.
     *
     * @param value l'identifiant au format String
     * @return l'UUID correspondant, ou null si la valeur est absente ou invalide
     */
    private static UUID uuidOrNull(final String value) {
        if (Objects.isNull(value)) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }

    @Serial
    private static final long serialVersionUID = 2804361185946718263L;
    private String clientIdentifier;
    private String vehiculeIdentifier;
    private String startDate;
    private String endDate;
}