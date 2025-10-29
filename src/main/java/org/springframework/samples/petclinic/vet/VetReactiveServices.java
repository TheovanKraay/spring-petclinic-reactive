package org.springframework.samples.petclinic.vet;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.samples.petclinic.reflist.ReferenceListCosmosDao;
import org.springframework.samples.petclinic.utils.MappingUtils;
import org.springframework.samples.petclinic.vet.db.VetEntity;
import org.springframework.samples.petclinic.vet.db.VetCosmosRepository;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Implementation of services for Vet. 
 * 
 * This class leverages on multiple repositories (vet, reference lists) 
 * to compose data needed at UI level.
 */
@Component
@Validated
public class VetReactiveServices implements InitializingBean {
    
    /** Group constants relative to Data Model in single place for the domain. */
    public static final String VET_SPECIALTY = "vet_specialty";
    
    /** Default values for the vet specialties. */
    public Set<String> default_vet_specialties = new HashSet<>(
            Arrays.asList("dentistry", "radiology", "surgery"));
    
    /** Implementation of Crud operations for vets. */
    private final VetCosmosRepository vetRepository;
    
    /** Implementation of CRUD operations for references lists (here for vet specialties). */
    private ReferenceListCosmosDao refDao;
    
    /**
     * Constructor with Implementations or repositories.
     * @param vetRepo
     */
    public VetReactiveServices(VetCosmosRepository vetRepo, ReferenceListCosmosDao refDao) {
        this.vetRepository = vetRepo;
        this.refDao  = refDao;
    }
    
    /**
     * Spring interface {@link InitializingBean} let you execute some
     * code after bean has been initialized.
     * 
     * Here we enter default values for Vet and Vet Specialties.
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        
        // Ref list
        refDao.saveList(VET_SPECIALTY, default_vet_specialties).subscribe();
        
        // Add all vets entities
        vetRepository.save(new VetEntity("11111111-1111-1111-1111-111111111111", "vet",
                "James", "Carter", new HashSet<String>())).subscribe();
        vetRepository.save(new VetEntity("22222222-2222-2222-2222-222222222222", "vet", 
                "Helen", "Leary", new HashSet<String>(Arrays.asList("radiology")))).subscribe();
        vetRepository.save(new VetEntity("33333333-3333-3333-3333-333333333333", "vet", 
                "Linda", "Douglas", new HashSet<String>(Arrays.asList("dentistry", "surgery")))).subscribe();
        vetRepository.save(new VetEntity("44444444-4444-4444-4444-444444444444", "vet", 
                "Rafael", "Ortega", new HashSet<String>(Arrays.asList("surgery")))).subscribe();
        vetRepository.save(new VetEntity("55555555-5555-5555-5555-555555555555", "vet",
                "Henry", "Stevens", new HashSet<String>(Arrays.asList("radiology")))).subscribe();
        vetRepository.save(new VetEntity("66666666-6666-6666-6666-666666666666", "vet",
                "Sharon", "Jenkins", new HashSet<String>())).subscribe();
    }
    
    /**
     * Retrieve all vets from the database.
     * 
     * @return
     *      a Flux (reactor) with the stream of Vets.
     */
    public Flux<Vet> findAllVets() {
        return vetRepository.findAll()
                   .map(MappingUtils::mapEntityAsVet);  
    }
    
    /**
     * Find a Vet from its unique identifier.
     * 
     * @param vetId
     *      unique vet identifier
     * @return
     *      Mono (reactor) containing the vet or empty
     */
    public Mono<Vet> findVetById(@NotBlank String vetId) {
        return vetRepository.findById(vetId)
                   .map(MappingUtils::mapEntityAsVet);
    }
    
    public Mono<Vet> createVet(@NotNull Vet vet) {
        VetEntity ve = MappingUtils.mapVetAsEntity(vet);
        return vetRepository.save(ve)
                   .map(MappingUtils::mapEntityAsVet);
    }
    
    public Mono<Void> deleteVetById(@NotBlank String vetId) {
        return vetRepository.deleteById(vetId);
    }
    
    // --- Operations on Vet Specialties ---
    
    public Mono<Set<String>> listVetSpecialtiesCodes() {
        return refDao.findReferenceList(VET_SPECIALTY);
    }
                
    public Mono<Set<VetSpecialty>> listVetSpecialties() {
        return refDao.findReferenceList(VET_SPECIALTY)
                     .map(Set::stream)
                     .map(s -> s.map(VetSpecialty::new)
                     .collect(Collectors.toSet()));
    }
    
    public Mono<String> addVetSpecialty(String value) {
        return refDao.addToReferenceList(VET_SPECIALTY, value);
    }
    
    public Mono<Void> removeVetSpecialty(String value) {
        return refDao.removeFromReferenceList(VET_SPECIALTY, value);
    }
    
    public Mono<String> replaceVetSpecialty(String oldValue, String newValue) {
        return removeVetSpecialty(oldValue).then(addVetSpecialty(newValue));
    }

    
    
}
