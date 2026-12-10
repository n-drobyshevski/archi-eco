package com.wgt.imt.architecture.interfaces.rest;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.ClientRepository;
import com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.entities.AdresseEntity;
import com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.entities.ClientEntity;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.ContratRepository;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.entities.ContratEntity;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.VehiculeRepository;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.entities.VehiculeEntity;
import com.wgt.imt.architecture.infrastructures.configurations.ClockConfiguration;
import com.wgt.imt.architecture.infrastructures.events.contrats.model.EtatContratEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.time.LocalDate;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests d'intégration des endpoints REST des clients et des véhicules,
 * et de la mise à jour de l'état d'un véhicule suite à un événement de contrat.
 *
 * <p>Les prérequis Docker sont ceux du README commun des tests.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@DisplayName("Clients et véhicules (intégration)")
class ClientsAndVehiculesControllerIntegrationTest {

    private static final UUID CLIENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID VEHICULE_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
    private static final UUID CONTRAT_ID = UUID.fromString("30000000-0000-0000-0000-000000000001");
    private static final String CLIENTS_URL = "/api/imt/v1/clients";
    private static final String VEHICULES_URL = "/api/imt/v1/vehicules";

    @Container
    private static final MongoDBContainer MONGO = new MongoDBContainer(DockerImageName.parse("mongo:8.0.4"));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private VehiculeRepository vehiculeRepository;

    @Autowired
    private ContratRepository contratRepository;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @DynamicPropertySource
    static void configureMongo(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", MONGO::getReplicaSetUrl);
    }

    @BeforeEach
    void seedDatabase() {
        cleanDatabase();
        clientRepository.save(ClientEntity.builder()
                .identifier(CLIENT_ID.toString())
                .lastname("Martin")
                .firstname("Alice")
                .birthdate(LocalDate.of(1990, 5, 12))
                .licenseNumber("120575100123")
                .address(AdresseEntity.builder()
                        .street("12 rue de la Paix")
                        .zipCode("59000")
                        .city("Lille")
                        .country("France")
                        .build())
                .build());
        vehiculeRepository.save(VehiculeEntity.builder()
                .identifier(VEHICULE_ID.toString())
                .brand("Renault")
                .model("Clio")
                .motorisation("ESSENCE")
                .color("Bleu")
                .registration("AB-123-CD")
                .acquisitionDate(LocalDate.of(2022, 3, 1))
                .etat("DISPONIBLE")
                .build());
    }

    @AfterEach
    void cleanDatabase() {
        clientRepository.deleteAll();
        vehiculeRepository.deleteAll();
        contratRepository.deleteAll();
    }

    private void saveContrat(final String etat) {
        final LocalDate today = LocalDate.now(ClockConfiguration.ZONE);
        contratRepository.save(ContratEntity.builder()
                .identifier(CONTRAT_ID.toString())
                .clientIdentifier(CLIENT_ID.toString())
                .vehiculeIdentifier(VEHICULE_ID.toString())
                .startDate(today)
                .endDate(today.plusDays(3))
                .etat(etat)
                .build());
    }

    private String vehiculeBody(final String registration) {
        return """
                {"brand":"Peugeot","model":"208","motorisation":"DIESEL","color":"Rouge",
                "registration":"%s","acquisitionDate":"2023-01-15"}
                """.formatted(registration);
    }

    private String clientBody(final String birthdate, final String licenseNumber) {
        return """
                {"lastname":"Durand","firstname":"Paul","birthdate":"%s","licenseNumber":"%s",
                "address":{"street":"1 rue Neuve","zipCode":"75001","city":"Paris","country":"France"}}
                """.formatted(birthdate, licenseNumber);
    }

    @Test
    @DisplayName("Devrait créer un véhicule")
    void shouldCreateVehicule() throws Exception {
        mockMvc.perform(post(VEHICULES_URL).contentType(MediaType.APPLICATION_JSON).content(vehiculeBody("ZZ-999-ZZ")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.etat").value("DISPONIBLE"));
    }

    @Test
    @DisplayName("Devrait passer un véhicule EN_PANNE")
    void shouldSetVehiculeEnPanne() throws Exception {
        mockMvc.perform(patch(VEHICULES_URL + "/" + VEHICULE_ID + "/etat")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"etat\":\"EN_PANNE\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(VEHICULES_URL + "/" + VEHICULE_ID))
                .andExpect(jsonPath("$.etat").value("EN_PANNE"));
    }

    @Test
    @DisplayName("Devrait refuser la suppression d'un véhicule avec un contrat actif")
    void shouldRefuseDeleteVehiculeWithActiveContrat() throws Exception {
        saveContrat(EtatContratEnum.EN_COURS.name());

        mockMvc.perform(delete(VEHICULES_URL + "/" + VEHICULE_ID))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Devrait refuser un client mineur")
    void shouldRefuseMinorClient() throws Exception {
        final String birthdate = LocalDate.now(ClockConfiguration.ZONE).minusYears(17).toString();

        mockMvc.perform(post(CLIENTS_URL).contentType(MediaType.APPLICATION_JSON).content(clientBody(birthdate, "999888777666")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Devrait passer le véhicule EN_LOCATION puis DISPONIBLE selon les événements du contrat")
    void shouldUpdateVehiculeFromContratEvents() {
        publishContratEvent(EtatContratEnum.EN_COURS);
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertEquals("EN_LOCATION", vehiculeRepository.findById(VEHICULE_ID.toString()).orElseThrow().getEtat()));

        publishContratEvent(EtatContratEnum.TERMINE);
        await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertEquals("DISPONIBLE", vehiculeRepository.findById(VEHICULE_ID.toString()).orElseThrow().getEtat()));
    }

    private void publishContratEvent(final EtatContratEnum etat) {
        eventPublisher.publishEvent(new EtatContratEvent(this, CONTRAT_ID, CLIENT_ID, VEHICULE_ID, etat, "Test"));
    }
}
