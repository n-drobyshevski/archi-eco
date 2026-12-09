package com.wgt.imt.architecture.interfaces.rest.vehicules.model.output;

import com.wgt.imt.architecture.business.common.utils.DateImtUtils;
import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.interfaces.rest.common.model.output.AbstractOutput;
import lombok.*;

import java.io.Serial;

/**
 * Classe dédiée à la restitution d'un véhicule via l'API REST.
 *
 * Ces attributs sont faiblement typés pour sérialiser les données exactement comme on le souhaite (on ne laisse pas faire le framework).
 */
@Getter
@Builder(toBuilder = true)
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString
public class VehiculeOutput extends AbstractOutput {

    /**
     * Convertit un objet Vehicule en un objet VehiculeOutput.
     *
     * @param vehicule : L'objet Vehicule à convertir.
     * @return Un nouvel objet VehiculeOutput avec les valeurs fournies.
     */
    public static VehiculeOutput from(final Vehicule vehicule) {
        return VehiculeOutput.builder()
                .identifier(vehicule.getIdentifier().toString())
                .brand(vehicule.getBrand())
                .model(vehicule.getModel())
                .motorisation(vehicule.getMotorisation().name())
                .color(vehicule.getColor())
                .registration(vehicule.getRegistration())
                .acquisitionDate(DateImtUtils.formatOrNull(vehicule.getAcquisitionDate()))
                .etat(vehicule.getEtat().name())
                .build();
    }

    @Serial
    private static final long serialVersionUID = 7265039481726350918L;
    private final String identifier;
    private final String brand;
    private final String model;
    private final String motorisation;
    private final String color;
    private final String registration;
    private final String acquisitionDate;
    private final String etat;
}
