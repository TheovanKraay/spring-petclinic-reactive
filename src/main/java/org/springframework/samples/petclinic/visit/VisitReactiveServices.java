package org.springframework.samples.petclinic.visit;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.springframework.samples.petclinic.pet.Pet;
import org.springframework.samples.petclinic.pet.db.PetCosmosRepository;
import org.springframework.samples.petclinic.utils.MappingUtils;
import org.springframework.samples.petclinic.visit.db.VisitEntity;
import org.springframework.samples.petclinic.visit.db.VisitCosmosRepository;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Implementation of services for Visit
 * 
 * This class leverages on multiple repositories (visit, pet, reference lists) 
 * to compose data needed at UI level.
 */
@Component
@Validated
public class VisitReactiveServices {
    
    /** Implementation of Crud operations for pets. */
    private PetCosmosRepository petRepository;
    
    /** Implementation of Crud operations for visits. */
    private VisitCosmosRepository visitRepository;
    
    /**
     * Visit services.
     */
    public VisitReactiveServices(PetCosmosRepository petRepo, VisitCosmosRepository visitRepo) {
        this.petRepository = petRepo;
        this.visitRepository = visitRepo;
    }
    
    /**
     * Retrieve all visits from the database.
     * 
     * @return
     *      a Flux (reactor) with the stream of Visits.
     */
    public Flux<Visit> findAllVisits() {
        return visitRepository.findAll()
                   .map(MappingUtils::mapEntityAsVisit)
                   .flatMap(this::populatePetForVisit);
    }
    
    /**
     * Retrieve a visit from its identifier in DB.
     * 
     * @return
     *      a Mono of Visit or empty
     */
    public Mono<Visit> findVisitById(@NotBlank String visitId) {
        return visitRepository.findById(visitId)
                   .map(MappingUtils::mapEntityAsVisit)
                   .flatMap(this::populatePetForVisit);
    }
    
    /**
     * Create a visit in table visits
     * 
     * @param v
     *      current Visit Bean
     * @return
     *      Visit with generated ID
     */
    public Mono<Visit> createVisit(@NotNull Visit v) {
        VisitEntity ve = MappingUtils.mapVisitAsEntity(v);
        return visitRepository.save(ve)
                   .map(MappingUtils::mapEntityAsVisit);
    }
    
    /**
     * Delete a visit from its id if it exists.
     *
     * @param visitId
     *      unique visit identifier
     * @return
     *      empty mono
     */
    public Mono<Void> deleteVisitById(String visitId) {
        return visitRepository.deleteById(visitId);
    }

    /**
     * Populate a visit with its pet information
     */
    private Mono<Visit> populatePetForVisit(@NotNull Visit visit) {
        return petRepository.findById(visit.getPet().getId())
                .map(MappingUtils::mapEntityAsPet)
                .doOnNext(visit::setPet)
                .map(pet -> visit);
    }
}
