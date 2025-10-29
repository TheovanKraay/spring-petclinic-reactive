package org.springframework.samples.petclinic.owner.db;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;

import com.azure.spring.data.cosmos.core.mapping.Container;
import com.azure.spring.data.cosmos.core.mapping.GeneratedValue;
import com.azure.spring.data.cosmos.core.mapping.PartitionKey;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents an Owner in the data access layer (Cosmos DB)
 */
@Data
@NoArgsConstructor
@Container(containerName = "owners")
public class OwnerEntity implements Serializable {

    /** Serial.*/
    private static final long serialVersionUID = 313944474970753001L;
    
    @Id
    @GeneratedValue
    private String id;

    @PartitionKey
    private String partitionKey = "owner";
    
    private String firstName;
    private String lastName;
    private String address;
    private String city;
    private String telephone;
    
    // Embedded pets for this owner
    private List<String> petIds = new ArrayList<>();
    
    /** Constructor with initialized identifier. */
    public OwnerEntity(String id) {
        this.id = id;
    }

}
