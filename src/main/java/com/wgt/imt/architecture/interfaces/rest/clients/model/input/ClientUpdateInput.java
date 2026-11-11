package com.wgt.imt.architecture.interfaces.rest.clients.model.input;

import com.wgt.imt.architecture.business.clients.model.Client;
import com.wgt.imt.architecture.business.common.utils.DateImtUtils;
import com.wgt.imt.architecture.interfaces.rest.common.model.input.AbstractUpdateInput;
import com.wgt.imt.architecture.interfaces.rest.common.model.input.UpdatableProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serial;

/**
 * Classe dédiée à la mise à jour d'un client via l'API REST.
 *
 * Ces attributs sont faiblement typés pour permettre une validation et un traitement ultérieur dans la couche de service.
 * De plus, ils sont encapsulés dans des propriétés modifiables pour indiquer si une mise à jour est nécessaire ou non.
 */
@Getter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ToString
public class ClientUpdateInput extends AbstractUpdateInput {

    /**
     * Convertit un ClientUpdateInput en un objet Client en utilisant les valeurs déjà sauvegardées.
     * Si une valeur n'est pas modifiée dans l'input, la valeur déjà sauvegardée est conservée.
     *
     * @param input        : L'objet ClientUpdateInput contenant les nouvelles valeurs.
     * @param alreadySaved : L'objet Client déjà sauvegardé dans la base de données.
     * @return Un nouvel objet Client avec les valeurs mises à jour.
     */
    public static Client from(final ClientUpdateInput input, final Client alreadySaved) {
        return alreadySaved.toBuilder()
                .lastname(input.getLastname().defaultIfNotOverwrite(alreadySaved.getLastname()))
                .firstname(input.getFirstname().defaultIfNotOverwrite(alreadySaved.getFirstname()))
                .birthdate(input.getBirthdate().defaultIfNotOverwrite(DateImtUtils::parseOrNull, alreadySaved.getBirthdate()))
                .licenseNumber(input.getLicenseNumber().defaultIfNotOverwrite(alreadySaved.getLicenseNumber()))
                .address(input.getAddress().defaultIfNotOverwrite(AdresseInput::convert, alreadySaved.getAddress()))
                .build();
    }

    @Serial
    private static final long serialVersionUID = -6190479828349200043L;
    private UpdatableProperty<String> lastname = UpdatableProperty.empty();
    private UpdatableProperty<String> firstname = UpdatableProperty.empty();
    private UpdatableProperty<String> birthdate = UpdatableProperty.empty();
    private UpdatableProperty<String> licenseNumber = UpdatableProperty.empty();
    private UpdatableProperty<AdresseInput> address = UpdatableProperty.empty();

    /**
     * Permet à Jackson, lors de la désérialisation, de savoir si le champ "lastname" a été modifié ou non.
     * @param lastname : Nouvelle valeur du nom de famille. Si null, cela signifie qu'on supprime la valeur.
     */
    public void setLastname(final String lastname) {
        this.lastname = UpdatableProperty.makesChanges(lastname);
    }

    /**
     * Permet à Jackson, lors de la désérialisation, de savoir si le champ "firstname" a été modifié ou non.
     * @param firstname : Nouvelle valeur du prénom. Si null, cela signifie qu'on supprime la valeur.
     */
    public void setFirstname(final String firstname) {
        this.firstname = UpdatableProperty.makesChanges(firstname);
    }

    /**
     * Permet à Jackson, lors de la désérialisation, de savoir si le champ "birthdate" a été modifié ou non.
     * @param birthdate : Nouvelle date de naissance au format yyyy-MM-dd. Si null, cela signifie qu'on supprime la valeur.
     */
    public void setBirthdate(final String birthdate) {
        this.birthdate = UpdatableProperty.makesChanges(birthdate);
    }

    /**
     * Permet à Jackson, lors de la désérialisation, de savoir si le champ "licenseNumber" a été modifié ou non.
     * @param licenseNumber : Nouveau numéro de permis. Si null, cela signifie qu'on supprime la valeur.
     */
    public void setLicenseNumber(final String licenseNumber) {
        this.licenseNumber = UpdatableProperty.makesChanges(licenseNumber);
    }

    /**
     * Permet à Jackson, lors de la désérialisation, de savoir si le champ "address" a été modifié ou non.
     * @param address : Nouvelle adresse (remplace l'adresse entière). Si null, cela signifie qu'on supprime la valeur.
     */
    public void setAddress(final AdresseInput address) {
        this.address = UpdatableProperty.makesChanges(address);
    }
}
