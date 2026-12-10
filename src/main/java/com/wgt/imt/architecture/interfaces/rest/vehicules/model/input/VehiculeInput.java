package com.wgt.imt.architecture.interfaces.rest.vehicules.model.input;

import com.wgt.imt.architecture.business.common.model.MotorisationEnum;
import com.wgt.imt.architecture.business.common.utils.DateImtUtils;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.interfaces.rest.common.model.input.AbstractInput;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serial;
import java.util.UUID;

/**
 * Classe dédiée à la création d'un véhicule via l'API REST.
 * Un véhicule entre toujours dans le parc disponible : l'état n'est pas saisi par le client de l'API.
 *
 * Ces attributs sont faiblement typés pour permettre une validation et un traitement ultérieur dans la couche de service.
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString
public class VehiculeInput extends AbstractInput {

    /**
     * Convertit un VehiculeInput en un objet Vehicule.
     * Une motorisation inconnue ou INCONNU donne null, c'est ensuite la validation des contraintes qui rejette l'objet.
     *
     * @param input : L'objet VehiculeInput contenant les valeurs à convertir.
     * @return Un nouvel objet Vehicule avec les valeurs fournies.
     */
    public static Vehicule convert(final VehiculeInput input) {
        return Vehicule.builder()
                .identifier(UUID.randomUUID())
                .brand(input.getBrand())
                .model(input.getModel())
                .motorisation(MotorisationEnum.from(input.getMotorisation()).filter(motorisation -> motorisation != MotorisationEnum.INCONNU).orElse(null))
                .color(input.getColor())
                .registration(input.getRegistration())
                .acquisitionDate(DateImtUtils.parseOrNull(input.getAcquisitionDate()))
                .build();
    }

    @Serial
    private static final long serialVersionUID = 4719203856641027385L;
    private String brand;
    private String model;
    private String motorisation;
    private String color;
    private String registration;
    private String acquisitionDate;
}
