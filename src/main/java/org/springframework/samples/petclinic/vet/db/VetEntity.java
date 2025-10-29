package org.springframework.samples.petclinic.vet.db;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import org.springframework.data.annotation.Id;

import com.azure.spring.data.cosmos.core.mapping.Container;
import com.azure.spring.data.cosmos.core.mapping.GeneratedValue;
import com.azure.spring.data.cosmos.core.mapping.PartitionKey;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a Veterinarian (Vet) in the Data Access layer (Cosmos DB)
 *
 * @author Cedrick LUNVEN (@clunven) - Original Cassandra version
 * @author Converted to Azure Cosmos DB
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Container(containerName = "vets")
public class VetEntity implements Serializable {

    /** Serial. */
    private static final long serialVersionUID = 7407715795842376538L;
    
    @Id
    @GeneratedValue
    private String id;

    @PartitionKey
    private String partitionKey = "vet";
    
    private String firstName;
    private String lastName;
    private Set<String> specialties = new HashSet<>();  
        
    /**
     * Constructor with initialized uid
     */
    public VetEntity(String id) {
        this.id = id;
    }
    
}
