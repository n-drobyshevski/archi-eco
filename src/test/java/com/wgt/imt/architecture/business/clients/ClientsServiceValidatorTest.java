package com.wgt.imt.architecture.business.clients;

import com.wgt.imt.architecture.business.clients.model.Adresse;
import com.wgt.imt.architecture.business.clients.model.Client;
import com.wgt.imt.architecture.business.common.exception.ConflictValidationException;
import com.wgt.imt.architecture.business.common.exception.ConstraintValidationException;
import com.wgt.imt.architecture.business.common.exception.NotFoundValidationException;
import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.clients.ClientsBddService;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.ContratsBddService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClientsServiceValidator")
class ClientsServiceValidatorTest {

    @Mock
    private ClientsBddService clientsBddService;

    @Mock
    private ContratsBddService contratsBddService;

    private ClientsServiceValidator clientsService;
    private Client client;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneId.of("Europe/Paris"));
        clientsService = new ClientsServiceValidator(clientsBddService, contratsBddService, clock);
        client = Client.builder()
                .lastname("Dupont")
                .firstname("Jean")
                .birthdate(LocalDate.of(1990, 5, 12))
                .licenseNumber("120575100123")
                .address(Adresse.builder()
                        .street("12 rue de la Paix")
                        .zipCode("59000")
                        .city("Lille")
                        .build())
                .build();
    }

    @Test
    @DisplayName("Devrait valider et enregistrer un nouveau client")
    void shouldValidateAndCreateNewClient() {
        when(clientsBddService.getAll()).thenReturn(Collections.emptyList());
        when(clientsBddService.save(client)).thenReturn(client);

        assertEquals(client, clientsService.create(client));

        verify(clientsBddService).save(client);
    }

    @Test
    @DisplayName("Ne devrait pas enregistrer un client aux champs invalides")
    void shouldRejectClientWithInvalidConstraints() {
        Client invalidClient = client.toBuilder().lastname("Dupont1").build();

        assertThrows(ConstraintValidationException.class, () -> clientsService.create(invalidClient));

        verify(clientsBddService, never()).save(any());
    }

    @Test
    @DisplayName("Ne devrait pas enregistrer un client déjà existant")
    void shouldRejectDuplicateClient() {
        Client existingClient = client.toBuilder()
                .identifier(UUID.randomUUID())
                .lastname("DUPONT")
                .firstname("JEAN")
                .build();
        when(clientsBddService.getAll()).thenReturn(List.of(existingClient));

        assertThrows(ConflictValidationException.class, () -> clientsService.create(client));

        verify(clientsBddService, never()).save(any());
    }

    @Test
    @DisplayName("Devrait valider et enregistrer un client modifié")
    void shouldValidateAndUpdateClient() {
        clientsService.update(client);

        verify(clientsBddService).save(client);
    }

    @Test
    @DisplayName("Ne devrait pas enregistrer un client modifié aux données invalides")
    void shouldRejectUpdateWithInvalidData() {
        Client invalidClient = client.toBuilder().licenseNumber("abc").build();

        assertThrows(ConstraintValidationException.class, () -> clientsService.update(invalidClient));

        verifyNoInteractions(clientsBddService);
    }

    @Test
    @DisplayName("Ne devrait pas enregistrer un client mineur")
    void shouldRejectMinorClient() {
        Client mineur = client.toBuilder().birthdate(LocalDate.of(2010, 1, 1)).build();

        assertThrows(ConstraintValidationException.class, () -> clientsService.create(mineur));

        verify(clientsBddService, never()).save(any());
    }

    @Test
    @DisplayName("Ne devrait pas enregistrer un client dont le permis est déjà utilisé")
    void shouldRejectAlreadyUsedLicense() {
        Client autreClient = client.toBuilder()
                .identifier(UUID.randomUUID())
                .lastname("Martin")
                .build();
        when(clientsBddService.getAll()).thenReturn(List.of(autreClient));

        assertThrows(ConflictValidationException.class, () -> clientsService.create(client));

        verify(clientsBddService, never()).save(any());
    }

    @Test
    @DisplayName("Devrait enregistrer un client modifié sans se compter lui-même comme doublon")
    void shouldUpdateClientWithoutCountingItself() {
        when(clientsBddService.getAll()).thenReturn(List.of(client));

        clientsService.update(client);

        verify(clientsBddService).save(client);
    }

    @Test
    @DisplayName("Ne devrait pas enregistrer un client modifié avec le permis d'un autre client")
    void shouldRejectUpdateWithLicenseOfAnotherClient() {
        Client autreClient = client.toBuilder()
                .identifier(UUID.randomUUID())
                .lastname("Martin")
                .build();
        when(clientsBddService.getAll()).thenReturn(List.of(autreClient));

        assertThrows(ConflictValidationException.class, () -> clientsService.update(client));

        verify(clientsBddService, never()).save(any());
    }

    @Test
    @DisplayName("Devrait supprimer un client sans contrat actif")
    void shouldDeleteClientWithoutActiveContrat() {
        when(clientsBddService.get(client.getIdentifier())).thenReturn(Optional.of(client));
        when(contratsBddService.getAllByClient(client.getIdentifier())).thenReturn(List.of());

        clientsService.delete(client.getIdentifier());

        verify(clientsBddService).delete(client.getIdentifier());
    }

    @Test
    @DisplayName("Ne devrait pas supprimer un client qui a un contrat en attente")
    void shouldRejectDeleteWhenContratIsActive() {
        Contrat enAttente = Contrat.builder()
                .clientIdentifier(client.getIdentifier())
                .vehiculeIdentifier(UUID.randomUUID())
                .etat(EtatContratEnum.EN_ATTENTE)
                .build();
        when(clientsBddService.get(client.getIdentifier())).thenReturn(Optional.of(client));
        when(contratsBddService.getAllByClient(client.getIdentifier())).thenReturn(List.of(enAttente));

        assertThrows(ConflictValidationException.class, () -> clientsService.delete(client.getIdentifier()));

        verify(clientsBddService, never()).delete(any());
    }

    @Test
    @DisplayName("Ne devrait pas supprimer un client inconnu")
    void shouldRejectDeleteOfUnknownClient() {
        when(clientsBddService.get(client.getIdentifier())).thenReturn(Optional.empty());

        assertThrows(NotFoundValidationException.class, () -> clientsService.delete(client.getIdentifier()));

        verify(clientsBddService, never()).delete(any());
    }
}
