package com.wgt.imt.architecture.infrastructures.bdd.contrats;

import com.wgt.imt.architecture.business.common.model.EtatContratEnum;
import com.wgt.imt.architecture.business.contrats.model.Contrat;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.ContratRepository;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.entities.ContratEntity;
import com.wgt.imt.architecture.infrastructures.bdd.contrats.repositories.mappers.ContratBddMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ContratsBddService")
class ContratsBddServiceTest {

    @Mock
    private ContratRepository contratRepository;

    @Mock
    private ContratBddMapper contratBddMapper;

    @InjectMocks
    private ContratsBddService contratsBddService;

    private UUID testUUID;
    private Contrat testContrat;
    private ContratEntity testContratEntity;

    @BeforeEach
    void setUp() {
        testUUID = UUID.randomUUID();

        testContrat = Contrat.builder()
                .identifier(testUUID)
                .clientIdentifier(UUID.randomUUID())
                .vehiculeIdentifier(UUID.randomUUID())
                .startDate(LocalDate.of(2026, 12, 1))
                .endDate(LocalDate.of(2026, 12, 8))
                .build();

        testContratEntity = new ContratEntity();
    }

    @Nested
    @DisplayName("exist(UUID)")
    class Exist {

        @Test
        @DisplayName("Devrait retourner true si le contrat existe")
        void shouldReturnTrueWhenContratExists() {
            // Given
            when(contratRepository.existsById(testUUID.toString())).thenReturn(true);

            // When & Then
            assertTrue(contratsBddService.exist(testUUID));
        }

        @Test
        @DisplayName("Devrait retourner false si l'UUID est null")
        void shouldReturnFalseWhenUUIDIsNull() {
            // When & Then
            assertFalse(contratsBddService.exist(null));
            verify(contratRepository, never()).existsById(any());
        }
    }

    @Nested
    @DisplayName("getAll()")
    class GetAll {

        @Test
        @DisplayName("Devrait retourner tous les contrats")
        void shouldReturnAllContrats() {
            // Given
            when(contratRepository.findAll()).thenReturn(List.of(testContratEntity));
            when(contratBddMapper.from(testContratEntity)).thenReturn(testContrat);

            // When
            Collection<Contrat> result = contratsBddService.getAll();

            // Then
            assertEquals(1, result.size());
            assertTrue(result.contains(testContrat));
        }

        @Test
        @DisplayName("Devrait gérer le cas où findAll retourne null")
        void shouldHandleNullFromFindAll() {
            // Given
            when(contratRepository.findAll()).thenReturn(null);

            // When & Then
            assertTrue(contratsBddService.getAll().isEmpty());
        }
    }

    @Nested
    @DisplayName("getAllByVehicule(UUID)")
    class GetAllByVehicule {

        @Test
        @DisplayName("Devrait retourner les contrats du véhicule")
        void shouldReturnContratsOfVehicule() {
            // Given
            UUID vehiculeIdentifier = testContrat.getVehiculeIdentifier();
            when(contratRepository.findAllByVehiculeIdentifier(vehiculeIdentifier.toString())).thenReturn(List.of(testContratEntity));
            when(contratBddMapper.from(testContratEntity)).thenReturn(testContrat);

            // When
            Collection<Contrat> result = contratsBddService.getAllByVehicule(vehiculeIdentifier);

            // Then
            assertEquals(1, result.size());
            verify(contratRepository, times(1)).findAllByVehiculeIdentifier(vehiculeIdentifier.toString());
        }

        @Test
        @DisplayName("Devrait retourner une collection vide si l'UUID est null")
        void shouldReturnEmptyCollectionWhenUUIDIsNull() {
            // When & Then
            assertTrue(contratsBddService.getAllByVehicule(null).isEmpty());
            verify(contratRepository, never()).findAllByVehiculeIdentifier(any());
        }
    }

    @Nested
    @DisplayName("getAllByClient(UUID)")
    class GetAllByClient {

        @Test
        @DisplayName("Devrait retourner les contrats du client")
        void shouldReturnContratsOfClient() {
            // Given
            UUID clientIdentifier = testContrat.getClientIdentifier();
            when(contratRepository.findAllByClientIdentifier(clientIdentifier.toString())).thenReturn(List.of(testContratEntity));
            when(contratBddMapper.from(testContratEntity)).thenReturn(testContrat);

            // When
            Collection<Contrat> result = contratsBddService.getAllByClient(clientIdentifier);

            // Then
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Devrait retourner une collection vide si l'UUID est null")
        void shouldReturnEmptyCollectionWhenUUIDIsNull() {
            // When & Then
            assertTrue(contratsBddService.getAllByClient(null).isEmpty());
            verify(contratRepository, never()).findAllByClientIdentifier(any());
        }
    }

    @Nested
    @DisplayName("getAllByEtat(EtatContratEnum)")
    class GetAllByEtat {

        @Test
        @DisplayName("Devrait retourner les contrats dans l'état demandé")
        void shouldReturnContratsInEtat() {
            // Given
            when(contratRepository.findAllByEtat("EN_COURS")).thenReturn(List.of(testContratEntity));
            when(contratBddMapper.from(testContratEntity)).thenReturn(testContrat);

            // When
            Collection<Contrat> result = contratsBddService.getAllByEtat(EtatContratEnum.EN_COURS);

            // Then
            assertEquals(1, result.size());
            verify(contratRepository, times(1)).findAllByEtat("EN_COURS");
        }

        @Test
        @DisplayName("Devrait retourner une collection vide si l'état est null")
        void shouldReturnEmptyCollectionWhenEtatIsNull() {
            // When & Then
            assertTrue(contratsBddService.getAllByEtat(null).isEmpty());
            verify(contratRepository, never()).findAllByEtat(any());
        }
    }

    @Nested
    @DisplayName("get(UUID)")
    class Get {

        @Test
        @DisplayName("Devrait retourner un contrat par son UUID")
        void shouldReturnContratByUUID() {
            // Given
            when(contratRepository.findById(testUUID.toString())).thenReturn(Optional.of(testContratEntity));
            when(contratBddMapper.from(testContratEntity)).thenReturn(testContrat);

            // When
            Optional<Contrat> result = contratsBddService.get(testUUID);

            // Then
            assertTrue(result.isPresent());
            assertEquals(testContrat, result.get());
        }

        @Test
        @DisplayName("Devrait retourner Optional.empty si le contrat n'existe pas")
        void shouldReturnEmptyOptionalWhenContratNotFound() {
            // Given
            when(contratRepository.findById(testUUID.toString())).thenReturn(Optional.empty());

            // When & Then
            assertFalse(contratsBddService.get(testUUID).isPresent());
            verify(contratBddMapper, never()).from(any());
        }

        @Test
        @DisplayName("Devrait retourner Optional.empty si l'UUID est null")
        void shouldReturnEmptyOptionalWhenUUIDIsNull() {
            // When & Then
            assertFalse(contratsBddService.get(null).isPresent());
            verify(contratRepository, never()).findById(any());
        }
    }

    @Nested
    @DisplayName("save(Contrat)")
    class Save {

        @Test
        @DisplayName("Devrait sauvegarder un contrat et le retourner")
        void shouldSaveContratAndReturnIt() {
            // Given
            when(contratBddMapper.to(testContrat)).thenReturn(testContratEntity);
            when(contratRepository.save(testContratEntity)).thenReturn(testContratEntity);
            when(contratBddMapper.from(testContratEntity)).thenReturn(testContrat);

            // When
            Contrat result = contratsBddService.save(testContrat);

            // Then
            assertEquals(testContrat, result);
            verify(contratRepository, times(1)).save(testContratEntity);
        }

        @Test
        @DisplayName("Devrait lever NullPointerException si le contrat est null")
        void shouldThrowNullPointerExceptionWhenContratIsNull() {
            // When & Then
            assertThrows(NullPointerException.class, () -> contratsBddService.save(null));
            verify(contratRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("delete(UUID)")
    class Delete {

        @Test
        @DisplayName("Devrait supprimer un contrat par son UUID")
        void shouldDeleteContratByUUID() {
            // When
            contratsBddService.delete(testUUID);

            // Then
            verify(contratRepository, times(1)).deleteById(testUUID.toString());
        }

        @Test
        @DisplayName("Ne devrait rien faire si l'UUID est null")
        void shouldDoNothingWhenUUIDIsNull() {
            // When
            contratsBddService.delete(null);

            // Then
            verify(contratRepository, never()).deleteById(any());
        }
    }
}