package org.springframework.samples.petclinic.visit.db;

import java.io.Serializable;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;

import com.azure.spring.data.cosmos.core.mapping.Container;
import com.azure.spring.data.cosmos.core.mapping.GeneratedValue;
import com.azure.spring.data.cosmos.core.mapping.PartitionKey;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Simple JavaBean domain object representing a visit to a clinic
 */
@Data
@NoArgsConstructor
@Container(containerName = "visits")
public class VisitEntity implements Serializable {
    
    /** Serial. */
    private static final long serialVersionUID = -4289614095154632364L;
    
    @Id
    @GeneratedValue
    private String id;
    
    @PartitionKey
    private String partitionKey = "visit";
    
    private String petId;
    private String description;
    private LocalDate visitDate;
    
    /**
     * Constructor with petId and visit Id.
     */
    public VisitEntity(String petId, String id) {
        this.petId = petId;
        this.id = id;
    }

}
