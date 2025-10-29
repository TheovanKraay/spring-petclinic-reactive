package org.springframework.samples.petclinic.pet.db;

import org.springframework.stereotype.Repository;

import com.azure.spring.data.cosmos.repository.ReactiveCosmosRepository;
import com.azure.spring.data.cosmos.repository.Query;

import reactor.core.publisher.Flux;

/**
 * Repository interface for Pet entities in Cosmos DB.
 */
@Repository
public interface PetCosmosRepository extends ReactiveCosmosRepository<PetEntity, String> {

    /**
     * Find pets by owner ID.
     */
    @Query("SELECT * FROM pets p WHERE p.ownerId = @ownerId")
    Flux<PetEntity> findByOwnerId(String ownerId);
}