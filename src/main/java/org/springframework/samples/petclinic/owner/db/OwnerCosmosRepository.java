package org.springframework.samples.petclinic.owner.db;

import org.springframework.stereotype.Repository;

import com.azure.spring.data.cosmos.repository.ReactiveCosmosRepository;
import com.azure.spring.data.cosmos.repository.Query;

import reactor.core.publisher.Flux;

/**
 * Repository interface for Owner entities in Cosmos DB.
 */
@Repository
public interface OwnerCosmosRepository extends ReactiveCosmosRepository<OwnerEntity, String> {

    /**
     * Find owners by last name.
     */
    @Query("SELECT * FROM owners o WHERE CONTAINS(o.lastName, @lastName)")
    Flux<OwnerEntity> findByLastName(String lastName);
}