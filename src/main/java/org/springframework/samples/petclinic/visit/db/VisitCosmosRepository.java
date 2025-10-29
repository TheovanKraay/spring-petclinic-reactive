package org.springframework.samples.petclinic.visit.db;

import org.springframework.stereotype.Repository;

import com.azure.spring.data.cosmos.repository.ReactiveCosmosRepository;
import com.azure.spring.data.cosmos.repository.Query;

import reactor.core.publisher.Flux;

/**
 * Repository interface for Visit entities in Cosmos DB.
 */
@Repository
public interface VisitCosmosRepository extends ReactiveCosmosRepository<VisitEntity, String> {

    /**
     * Find visits by pet ID.
     */
    @Query("SELECT * FROM visits v WHERE v.petId = @petId")
    Flux<VisitEntity> findByPetId(String petId);
}