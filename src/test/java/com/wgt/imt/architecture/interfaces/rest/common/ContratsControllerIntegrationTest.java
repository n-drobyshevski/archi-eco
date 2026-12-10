package com.wgt.imt.architecture.interfaces.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.ClientRepository;
import com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.entities.AdresseEntity;
import com.wgt.imt.architecture.infrastructures.bdd.clients.repositories.entities.ClientEntity;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.ContratRepository;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.entities.ContratEntity;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.VehiculeRepository;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.entities.VehiculeEntity;
import com.wgt.imt.architecture.infrastructures.configurations.ClockConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests d'intégration des endpoints REST des contrats.
 *
 * <p>Les prérequis Docker et les instructions d'exécution sont documentés dans le
 * <a href="../../../../../../README.md">README commun des tests</a>.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@DisplayName("ContratsController (intégration)")
class ContratsControllerIntegrationTest {

    private static final UUID CLIENT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID VEHICULE_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
    private static final UUID CONTRAT_ID = UUID.fromString("30000000-0000-0000-0000-000000000001");
    private static final String CONTRATS_URL = "/api/imt/v1/contrats";

    @Container
    private static final MongoDBContainer MONGO = new MongoDBContainer(DockerImageName.parse("mongo:8.0.4"));

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ContratRepository contratRepository;

    @Autowired
    private VehiculeRepository vehiculeRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private LocalDate today;

    @DynamicPropertySource
    static void configureMongo(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", MONGO::getReplicaSetUrl);
    }

    @BeforeEach
    void seedDatabase() {
        today = LocalDate.now(ClockConfiguration.ZONE);
        clientRepository.deleteAll();
        contratRepository.deleteAll();
        vehiculeRepository.deleteAll();
        vehiculeRepository.save(vehicule("DISPONIBLE"));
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
        contratRepository.save(contrat(CONTRAT_ID, today, today.plusDays(4), "EN_ATTENTE"));
    }

    @AfterEach
    void cleanDatabase() {
        clientRepository.deleteAll();
        contratRepository.deleteAll();
        vehiculeRepository.deleteAll();
    }

    private VehiculeEntity vehicule(final String etat) {
        return VehiculeEntity.builder()
                .identifier(VEHICULE_ID.toString())
                .brand("Renault")
                .model("Clio")
                .motorisation("ESSENCE")
                .color("Bleu")
                .registration("AB-123-CD")
                .acquisitionDate(LocalDate.of(2024, 3, 1))
                .etat(etat)
                .build();
    }

    private ContratEntity contrat(final UUID identifier, final LocalDate startDate, final LocalDate endDate, final String etat) {
        return ContratEntity.builder()
                .identifier(identifier.toString())
                .clientIdentifier(CLIENT_ID.toString())
                .vehiculeIdentifier(VEHICULE_ID.toString())
                .startDate(startDate)
                .endDate(endDate)
                .etat(etat)
                .build();
    }

    private String body(final UUID clientIdentifier, final LocalDate startDate, final LocalDate endDate) {
        return """
                {"clientIdentifier":"%s","vehiculeIdentifier":"%s","startDate":"%s","endDate":"%s"}
                """.formatted(clientIdentifier, VEHICULE_ID, startDate, endDate);
    }

    @Test
    @DisplayName("Devrait lister les contrats")
    void shouldListContrats() throws Exception {
        mockMvc.perform(get(CONTRATS_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].identifier").value(CONTRAT_ID.toString()));
    }

    @Test
    @DisplayName("Devrait créer un contrat en attente et l'enregistrer")
    void shouldCreateContratAndPersistIt() throws Exception {
        MvcResult result = mockMvc.perform(post(CONTRATS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(CLIENT_ID, today.plusDays(10), today.plusDays(12))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.etat").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.clientIdentifier").value(CLIENT_ID.toString()))
                .andReturn();

        String identifier = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("identifier").asText();
        assertTrue(contratRepository.existsById(identifier));
    }

    @Test
    @DisplayName("Devrait refuser un contrat avec un identifiant client mal formé")
    void shouldRejectMalformedClientIdentifier() throws Exception {
        mockMvc.perform(post(CONTRATS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clientIdentifier":"pas-un-uuid","vehiculeIdentifier":"%s","startDate":"%s","endDate":"%s"}
                                """.formatted(VEHICULE_ID, today.plusDays(10), today.plusDays(12))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Devrait refuser un contrat qui commence dans le passé")
    void shouldRejectContratStartingInThePast() throws Exception {
        mockMvc.perform(post(CONTRATS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(CLIENT_ID, today.minusDays(1), today.plusDays(2))))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Devrait refuser un contrat dont le client n'existe pas")
    void shouldRejectContratWithUnknownClient() throws Exception {
        mockMvc.perform(post(CONTRATS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(UUID.randomUUID(), today.plusDays(10), today.plusDays(12))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Devrait refuser un contrat dont le véhicule n'existe pas")
    void shouldRejectContratWithUnknownVehicule() throws Exception {
        mockMvc.perform(post(CONTRATS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clientIdentifier":"%s","vehiculeIdentifier":"%s","startDate":"%s","endDate":"%s"}
                                """.formatted(CLIENT_ID, UUID.randomUUID(), today.plusDays(10), today.plusDays(12))))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Devrait refuser un contrat sur un véhicule en panne")
    void shouldRejectContratOnBrokenVehicule() throws Exception {
        vehiculeRepository.save(vehicule("EN_PANNE"));

        mockMvc.perform(post(CONTRATS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(CLIENT_ID, today.plusDays(10), today.plusDays(12))))
                .andExpect(status().isConflict());

        assertEquals(1, contratRepository.count());
    }

    @Test
    @DisplayName("Devrait refuser un contrat qui chevauche un contrat existant")
    void shouldRejectOverlappingContrat() throws Exception {
        mockMvc.perform(post(CONTRATS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(CLIENT_ID, today.plusDays(2), today.plusDays(6))))
                .andExpect(status().isConflict());

        assertEquals(1, contratRepository.count());
    }

    @Test
    @DisplayName("Devrait retourner 404 pour un contrat inconnu")
    void shouldReturnNotFoundForUnknownContrat() throws Exception {
        mockMvc.perform(get(CONTRATS_URL + "/" + UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Devrait démarrer un contrat puis refuser de le redémarrer")
    void shouldStartContratOnlyOnce() throws Exception {
        mockMvc.perform(post(CONTRATS_URL + "/" + CONTRAT_ID + "/demarrer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etat").value("EN_COURS"));

        assertEquals("EN_COURS", contratRepository.findById(CONTRAT_ID.toString()).orElseThrow().getEtat());

        mockMvc.perform(post(CONTRATS_URL + "/" + CONTRAT_ID + "/demarrer"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Devrait terminer un contrat en cours avec la date de retour du jour")
    void shouldFinishRunningContrat() throws Exception {
        contratRepository.save(contrat(CONTRAT_ID, today, today.plusDays(4), "EN_COURS"));

        mockMvc.perform(post(CONTRATS_URL + "/" + CONTRAT_ID + "/terminer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etat").value("TERMINE"))
                .andExpect(jsonPath("$.returnDate").value(today.toString()));
    }

    @Test
    @DisplayName("Devrait annuler un contrat en attente")
    void shouldCancelWaitingContrat() throws Exception {
        mockMvc.perform(post(CONTRATS_URL + "/" + CONTRAT_ID + "/annuler"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etat").value("ANNULE"));
    }

    @Test
    @DisplayName("Devrait refuser de terminer un contrat en attente")
    void shouldRejectFinishingWaitingContrat() throws Exception {
        mockMvc.perform(post(CONTRATS_URL + "/" + CONTRAT_ID + "/terminer"))
                .andExpect(status().isConflict());
    }
}
