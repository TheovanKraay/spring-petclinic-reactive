package org.springframework.samples.petclinic.pet.db;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;

import com.azure.spring.data.cosmos.core.mapping.Container;
import com.azure.spring.data.cosmos.core.mapping.GeneratedValue;
import com.azure.spring.data.cosmos.core.mapping.PartitionKey;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a Pet in the data access layer (Cosmos DB)
 */
@Data
@NoArgsConstructor
@Container(containerName = "pets")
public class PetEntity implements Serializable {
    
    /** Serial id. */
    private static final long serialVersionUID = -5340639715920598448L;
    
    @Id
    @GeneratedValue
    private String id;
    
    @PartitionKey
    private String partitionKey = "pet";
    
    private String ownerId;
    private String petType;
    private String name;
    private LocalDate birthDate;
    
    // Embedded visit IDs for this pet
    private List<String> visitIds = new ArrayList<>();
    
    /**
     * Constructor from the id.
     */
    public PetEntity(String id) {
        this.id = id;
    }
}
