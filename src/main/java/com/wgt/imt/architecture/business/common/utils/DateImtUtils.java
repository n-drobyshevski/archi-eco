package com.wgt.imt.architecture.business.common.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * Classe utilitaire pour la conversion des dates reçues ou renvoyées par l'API REST.
 * Les dates sont échangées au format ISO (yyyy-MM-dd).
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DateImtUtils {

    /**
     * Convertit une chaîne au format ISO en date.
     * Une valeur absente ou mal formée donne null, c'est ensuite la validation des contraintes qui rejette l'objet.
     *
     * @param value la date au format yyyy-MM-dd
     * @return la date correspondante, ou null si la valeur est absente ou invalide
     */
    public static LocalDate parseOrNull(final String value) {
        if (Objects.isNull(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (final DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Convertit une date en chaîne au format ISO.
     *
     * @param value la date à convertir
     * @return la date au format yyyy-MM-dd, ou null si la date est absente
     */
    public static String formatOrNull(final LocalDate value) {
        return Objects.isNull(value)
                ? null
                : value.toString();
    }
}
