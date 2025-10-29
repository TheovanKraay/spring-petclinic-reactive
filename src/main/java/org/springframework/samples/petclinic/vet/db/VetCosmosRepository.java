package org.springframework.samples.petclinic.vet.db;

import org.springframework.stereotype.Repository;

import com.azure.spring.data.cosmos.repository.ReactiveCosmosRepository;

/**
 * Repository interface for Vet entities in Cosmos DB.
 */
@Repository
public interface VetCosmosRepository extends ReactiveCosmosRepository<VetEntity, String> {
    // All basic CRUD operations are inherited from ReactiveCosmosRepository
}