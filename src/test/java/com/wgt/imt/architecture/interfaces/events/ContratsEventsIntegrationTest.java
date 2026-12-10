package com.wgt.imt.architecture.interfaces.events;

import com.wgt.imt.architecture.business.common.model.EtatVehiculeEnum;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.ContratRepository;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.entities.ContratEntity;
import com.wgt.imt.architecture.infrastructures.configurations.ClockConfiguration;
import com.wgt.imt.architecture.infrastructures.events.vehicules.model.EtatVehiculeEvent;
import com.wgt.imt.architecture.infrastructures.schedulers.contrats.ContratsRetardScheduler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests d'intégration des règles liées au temps et aux événements sur les contrats.
 *
 */
@SpringBootTest
@Testcontainers
@DisplayName("Événements des contrats (intégration)")
class ContratsEventsIntegrationTest {

    private static final UUID VEHICULE_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");
    private static final UUID AUTRE_VEHICULE_ID = UUID.fromString("20000000-0000-0000-0000-000000000002");
    private static final UUID EN_ATTENTE_ID = UUID.fromString("30000000-0000-0000-0000-000000000001");
    private static final UUID EN_COURS_ID = UUID.fromString("30000000-0000-0000-0000-000000000002");
    private static final UUID AUTRE_VEHICULE_CONTRAT_ID = UUID.fromString("30000000-0000-0000-0000-000000000003");

    @Container
    private static final MongoDBContainer MONGO = new MongoDBContainer(DockerImageName.parse("mongo:8.0.4"));

    @Autowired
    private ContratRepository contratRepository;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private ContratsRetardScheduler contratsRetardScheduler;

    @DynamicPropertySource
    static void configureMongo(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", MONGO::getReplicaSetUrl);
    }

    @BeforeEach
    void seedDatabase() {
        final LocalDate today = LocalDate.now(ClockConfiguration.ZONE);
        contratRepository.deleteAll();
        contratRepository.saveAll(List.of(
                contrat(EN_ATTENTE_ID, VEHICULE_ID, today.plusDays(10), "EN_ATTENTE"),
                contrat(EN_COURS_ID, VEHICULE_ID, today, "EN_COURS"),
                contrat(AUTRE_VEHICULE_CONTRAT_ID, AUTRE_VEHICULE_ID, today.plusDays(10), "EN_ATTENTE")
        ));
    }

    @AfterEach
    void cleanDatabase() {
        contratRepository.deleteAll();
    }

    private ContratEntity contrat(final UUID identifier, final UUID vehiculeIdentifier, final LocalDate startDate, final String etat) {
        return this.contrat(identifier, vehiculeIdentifier, startDate, startDate.plusDays(3), etat);
    }

    private ContratEntity contrat(final UUID identifier, final UUID vehiculeIdentifier, final LocalDate startDate, final LocalDate endDate, final String etat) {
        return ContratEntity.builder()
                .identifier(identifier.toString())
                .clientIdentifier(UUID.randomUUID().toString())
                .vehiculeIdentifier(vehiculeIdentifier.toString())
                .startDate(startDate)
                .endDate(endDate)
                .etat(etat)
                .build();
    }

    private String etatDe(final UUID identifier) {
        return contratRepository.findById(identifier.toString()).orElseThrow().getEtat();
    }

    @Test
    @DisplayName("Devrait annuler les contrats en attente d'un véhicule déclaré en panne")
    void shouldCancelWaitingContratsWhenVehiculeBreaksDown() {
        // When
        eventPublisher.publishEvent(new EtatVehiculeEvent(this, VEHICULE_ID, EtatVehiculeEnum.EN_PANNE, "Panne moteur"));

        // Then
        await().atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> assertEquals("ANNULE", etatDe(EN_ATTENTE_ID)));
        assertEquals("EN_COURS", etatDe(EN_COURS_ID));
        assertEquals("EN_ATTENTE", etatDe(AUTRE_VEHICULE_CONTRAT_ID));
    }

    @Test
    @DisplayName("Ne devrait rien annuler si le véhicule redevient disponible")
    void shouldNotCancelWhenVehiculeBecomesAvailable() throws InterruptedException {
        // When
        eventPublisher.publishEvent(new EtatVehiculeEvent(this, VEHICULE_ID, EtatVehiculeEnum.DISPONIBLE, "Réparé"));
        Thread.sleep(500);

        // Then
        assertEquals("EN_ATTENTE", etatDe(EN_ATTENTE_ID));
    }

    @Test
    @DisplayName("Devrait passer en retard un contrat non rendu et annuler le contrat suivant qu'il bloque")
    void shouldMarkLateAndCancelBlockedContrat() {
        // Given
        final LocalDate today = LocalDate.now(ClockConfiguration.ZONE);
        final UUID vehicule = UUID.randomUUID();
        final UUID nonRendu = UUID.randomUUID();
        final UUID bloque = UUID.randomUUID();
        final UUID plusTard = UUID.randomUUID();
        contratRepository.saveAll(List.of(
                contrat(nonRendu, vehicule, today.minusDays(5), today.minusDays(1), "EN_COURS"),
                contrat(bloque, vehicule, today, today.plusDays(2), "EN_ATTENTE"),
                contrat(plusTard, vehicule, today.plusDays(7), today.plusDays(9), "EN_ATTENTE")
        ));

        // When
        contratsRetardScheduler.traiterRetards();

        // Then
        assertEquals("EN_RETARD", etatDe(nonRendu));
        assertEquals("ANNULE", etatDe(bloque));
        assertEquals("EN_ATTENTE", etatDe(plusTard));
    }
}
