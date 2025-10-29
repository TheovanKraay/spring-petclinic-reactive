package org.springframework.samples.petclinic.owner;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.springframework.samples.petclinic.owner.db.OwnerEntity;
import org.springframework.samples.petclinic.owner.db.OwnerCosmosRepository;
import org.springframework.samples.petclinic.pet.Pet;
import org.springframework.samples.petclinic.pet.db.PetCosmosRepository;
import org.springframework.samples.petclinic.utils.MappingUtils;
import org.springframework.samples.petclinic.visit.db.VisitCosmosRepository;
import org.springframework.samples.petclinic.visit.Visit;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Implementation of services for Owner. This class leverages
 * on multiple repositories (owner, pet, visit) to compose data needed at UI level.
 */
@Component
@Validated
public class OwnerReactiveServices {

    /** Implementation of Crud operations for owners. */
    private OwnerCosmosRepository ownerRepository;
    
    /** Implementation of Crud operations for pets. */
    private PetCosmosRepository petRepository;
    
    /** Implementation of Crud operations for visits. */
    private VisitCosmosRepository visitRepository;
    
    /**
     * Injection the different repositories through a constructor
     */
    public OwnerReactiveServices(OwnerCosmosRepository ownerRepo, PetCosmosRepository petRepo, VisitCosmosRepository visitRepo) {
        this.ownerRepository = ownerRepo;
        this.petRepository   = petRepo;
        this.visitRepository = visitRepo;
    }

    /**
     * Original user interface of PetClinic (not angular UI) expect to be able to 
     * retrieve owners based on they last_name. 
     * 
     * As Last_name is not the partition key
     * we used a secondary index for the implementation.
     * 
     * @param searchString
     *      last name search expression
     * 
     * @return
     *      a Flux (reactor) with the stream of Owners.
     */
    public Flux<Owner> findOwnersByName(@NotBlank String searchString) {
        return ownerRepository.findByLastName(searchString) // look for entities
                   .map(MappingUtils::mapEntityAsOwner);           // and map for exposition layer
    }
    
    /**
     * Retrieve all owners from the database.
     * 
     * @return
     *      a Flux (reactor) with the stream of Owners.
     */
    public Flux<Owner> findAllOwners() {
        return ownerRepository.findAll()
                   .map(MappingUtils::mapEntityAsOwner)
                   .flatMap(this::populateOwnerPets);  
    }

    /**
     * Find an owner from its unique identifier and populate
     * returned bean with Pets and visits.
     * 
     * @param ownerId
     *      unique owner identifier
     * @return
     *      Mono (reactor) containing the Owner or empty
     */
    public Mono<Owner> findOwnerById(@NotBlank String ownerId) {
        return ownerRepository.findById(ownerId)
                   .map(MappingUtils::mapEntityAsOwner)
                   .flatMap(this::populateOwner);
    }

    /**
     * Insert a new Owner in the database.
     * 
     * @return
     *      Mono (reactor) containing the initial input 
     */
    public Mono<Owner> createOwner(@NotNull Owner owner) {
        return ownerRepository.save(MappingUtils.mapOwnerAsEntity(owner))
                   .map(entity -> owner);
    }
    
    /**
     * Update the owner general informations. 
     * The underlying Pets and Visit are NOT updated.
     *
     * @param owner
     *      current owner
     * @return
     *      the owner updated and populated with visits and pets.
     */
    public Mono<Owner> updateOwner(@NotNull Owner owner) {
        return ownerRepository.save(MappingUtils.mapOwnerAsEntity(owner))
                   .map(entity -> owner)
                   .flatMap(this::populateOwnerPets);
    }

    /**
     * Delete an owner based on his unique identifier. Pets and visits are NOT deleted in cascade. 
     *
     * @param ownerId
     *      unique owner identifier
     * @return
     *      a Mono (Reactor) with Boolean indicating success.
     */
    public Mono<Boolean> deleteOwner(@NotBlank String ownerId) {
        return ownerRepository.deleteById(ownerId)
                   .then(Mono.just(true))
                   .onErrorReturn(false);
    }

    /**
     * Populate the owner objects with Pets and then Visits using other repositories.
     */
    private Mono<Owner> populateOwner(@NotNull Owner wbo) {
        return petRepository.findByOwnerId(wbo.getId())
                .map(MappingUtils::mapEntityAsPet)
                .flatMap(this::populateVisitsForPet)
                .collect((Supplier<Set<Pet>>) HashSet::new, Set::add)
                .doOnNext(wbo::setPets)
                .map(set -> wbo);
    }

    /**
     * Populate owner with pets (no visits)
     */
    private Mono<Owner> populateOwnerPets(@NotNull Owner wbo) {
        return petRepository.findByOwnerId(wbo.getId())
                .map(MappingUtils::mapEntityAsPet)
                .collect((Supplier<Set<Pet>>) HashSet::new, Set::add)
                .doOnNext(wbo::setPets)
                .map(set -> wbo);
    }

    /**
     * Populate a pet with its visits
     */
    private Mono<Pet> populateVisitsForPet(@NotNull Pet pet) {
        return visitRepository.findByPetId(pet.getId())
                .map(MappingUtils::mapEntityAsVisit)
                .collect((Supplier<Set<Visit>>) HashSet::new, Set::add)
                .doOnNext(pet::setVisits)
                .map(set -> pet);
    }

}
