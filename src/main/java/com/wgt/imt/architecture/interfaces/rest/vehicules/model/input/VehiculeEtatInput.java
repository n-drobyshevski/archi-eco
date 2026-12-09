package com.wgt.imt.architecture.interfaces.rest.vehicules.model.input;

import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.interfaces.rest.common.model.input.AbstractInput;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serial;

/**
 * Classe dédiée au changement d'état d'un véhicule via l'API REST.
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString
public class VehiculeEtatInput extends AbstractInput {

    /**
     * Convertit le texte reçu en état de véhicule, INCONNU si la valeur n'est pas reconnue.
     *
     * @param input : L'objet VehiculeEtatInput contenant l'état demandé.
     * @return L'état demandé.
     */
    public static EtatVehiculeEnum convert(final VehiculeEtatInput input) {
        return EtatVehiculeEnum.fromOrDefault(input.getEtat());
    }

    @Serial
    private static final long serialVersionUID = -8352061947410385762L;
    private String etat;
}
