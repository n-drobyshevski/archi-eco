package com.wgt.imt.architecture.interfaces.rest.clients.model.input;

import com.wgt.imt.architecture.business.clients.model.Adresse;
import com.wgt.imt.architecture.interfaces.rest.common.model.input.AbstractInput;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serial;
import java.util.Objects;

/**
 * Classe dédiée à la saisie d'une adresse via l'API REST (création ou mise à jour d'un client).
 *
 * Ces attributs sont faiblement typés pour permettre une validation et un traitement ultérieur dans la couche de service.
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString
public class AdresseInput extends AbstractInput {

    /**
     * Convertit un AdresseInput en un objet Adresse.
     *
     * @param input : L'objet AdresseInput contenant les valeurs à convertir (peut être null).
     * @return Un nouvel objet Adresse avec les valeurs fournies, ou null si aucune adresse n'est fournie.
     */
    public static Adresse convert(final AdresseInput input) {
        if (Objects.isNull(input)) {
            return null;
        }
        return Adresse.builder()
                .street(input.getStreet())
                .zipCode(input.getZipCode())
                .city(input.getCity())
                .country(Objects.requireNonNullElse(input.getCountry(), "France"))
                .build();
    }

    @Serial
    private static final long serialVersionUID = 4426158043178245890L;
    private String street;
    private String zipCode;
    private String city;
    private String country;
}
