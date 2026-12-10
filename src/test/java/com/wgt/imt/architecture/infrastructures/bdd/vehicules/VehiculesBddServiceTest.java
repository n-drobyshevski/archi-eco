package com.wgt.imt.architecture.infrastructures.bdd.vehicules;

import com.wgt.imt.architecture.business.vehicules.model.Vehicule;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.VehiculeRepository;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.entities.VehiculeEntity;
import com.wgt.imt.architecture.infrastructures.bdd.vehicules.repositories.mappers.VehiculeBddMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("VehiculesBddService")
class VehiculesBddServiceTest {

    @Mock
    private VehiculeRepository vehiculeRepository;

    @Mock
    private VehiculeBddMapper vehiculeBddMapper;

    @InjectMocks
    private VehiculesBddService vehiculesBddService;

    private UUID testUUID;
    private Vehicule testVehicule;
    private VehiculeEntity testVehiculeEntity;

    @BeforeEach
    void setUp() {
        testUUID = UUID.randomUUID();
        testVehicule = Vehicule.builder().identifier(testUUID).registration("AB-123-CD").build();
        testVehiculeEntity = new VehiculeEntity();
    }

    @Nested
    @DisplayName("exist(UUID)")
    class Exist {

        @Test
        @DisplayName("Devrait retourner true si le véhicule existe")
        void shouldReturnTrueWhenVehiculeExists() {
            // Given
            when(vehiculeRepository.existsById(testUUID.toString())).thenReturn(true);

            // When
            boolean result = vehiculesBddService.exist(testUUID);

            // Then
            assertTrue(result);
        }

        @Test
        @DisplayName("Devrait retourner false si le véhicule n'existe pas")
        void shouldReturnFalseWhenVehiculeDoesNotExist() {
            // Given
            when(vehiculeRepository.existsById(testUUID.toString())).thenReturn(false);

            // When
            boolean result = vehiculesBddService.exist(testUUID);

            // Then
            assertFalse(result);
        }
    }

    @Nested
    @DisplayName("getAll()")
    class GetAll {

        @Test
        @DisplayName("Devrait retourner tous les véhicules")
        void shouldReturnAllVehicules() {
            // Given
            when(vehiculeRepository.findAll()).thenReturn(List.of(testVehiculeEntity));
            when(vehiculeBddMapper.from(testVehiculeEntity)).thenReturn(testVehicule);

            // When
            Collection<Vehicule> result = vehiculesBddService.getAll();

            // Then
            assertEquals(1, result.size());
            assertTrue(result.contains(testVehicule));
        }

        @Test
        @DisplayName("Devrait retourner une collection vide si aucun véhicule")
        void shouldReturnEmptyCollectionWhenNoVehicules() {
            // Given
            when(vehiculeRepository.findAll()).thenReturn(Collections.emptyList());

            // When
            Collection<Vehicule> result = vehiculesBddService.getAll();

            // Then
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("get(UUID)")
    class Get {

        @Test
        @DisplayName("Devrait retourner un véhicule par son UUID")
        void shouldReturnVehiculeByUUID() {
            // Given
            when(vehiculeRepository.findById(testUUID.toString())).thenReturn(Optional.of(testVehiculeEntity));
            when(vehiculeBddMapper.from(testVehiculeEntity)).thenReturn(testVehicule);

            // When
            Optional<Vehicule> result = vehiculesBddService.get(testUUID);

            // Then
            assertEquals(Optional.of(testVehicule), result);
        }

        @Test
        @DisplayName("Devrait retourner Optional.empty si le véhicule n'existe pas")
        void shouldReturnEmptyOptionalWhenVehiculeNotFound() {
            // Given
            when(vehiculeRepository.findById(testUUID.toString())).thenReturn(Optional.empty());

            // When
            Optional<Vehicule> result = vehiculesBddService.get(testUUID);

            // Then
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("save(Vehicule)")
    class Save {

        @Test
        @DisplayName("Devrait sauvegarder un véhicule et le retourner")
        void shouldSaveVehiculeAndReturnIt() {
            // Given
            when(vehiculeBddMapper.to(testVehicule)).thenReturn(testVehiculeEntity);
            when(vehiculeRepository.save(testVehiculeEntity)).thenReturn(testVehiculeEntity);
            when(vehiculeBddMapper.from(testVehiculeEntity)).thenReturn(testVehicule);

            // When
            Vehicule result = vehiculesBddService.save(testVehicule);

            // Then
            assertEquals(testVehicule, result);
            verify(vehiculeRepository, times(1)).save(testVehiculeEntity);
        }
    }

    @Nested
    @DisplayName("delete(UUID)")
    class Delete {

        @Test
        @DisplayName("Devrait supprimer un véhicule par son UUID")
        void shouldDeleteVehiculeByUUID() {
            // When
            vehiculesBddService.delete(testUUID);

            // Then
            verify(vehiculeRepository, times(1)).deleteById(testUUID.toString());
        }
    }
}
