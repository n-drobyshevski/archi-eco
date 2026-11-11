package com.wgt.imt.architecture.interfaces.rest.clients.model.output;

import com.wgt.imt.architecture.business.clients.model.Adresse;
import com.wgt.imt.architecture.interfaces.rest.common.model.output.AbstractOutput;
import lombok.*;

import java.io.Serial;
import java.util.Objects;

/**
 * Classe dédiée à la restitution de l'adresse d'un client via l'API REST.
 */
@Getter
@Builder(toBuilder = true)
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString
public class AdresseOutput extends AbstractOutput {

    /**
     * Convertit un objet Adresse en un objet AdresseOutput.
     *
     * @param adresse : L'objet Adresse à convertir (peut être null).
     * @return Un nouvel objet AdresseOutput avec les valeurs fournies, ou null si l'adresse est absente.
     */
    public static AdresseOutput from(final Adresse adresse) {
        if (Objects.isNull(adresse)) {
            return null;
        }
        return AdresseOutput.builder()
                .street(adresse.getStreet())
                .zipCode(adresse.getZipCode())
                .city(adresse.getCity())
                .country(adresse.getCountry())
                .build();
    }

    @Serial
    private static final long serialVersionUID = 7019233515784465287L;
    private final String street;
    private final String zipCode;
    private final String city;
    private final String country;
}
