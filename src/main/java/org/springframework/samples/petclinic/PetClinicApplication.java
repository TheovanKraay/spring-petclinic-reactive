package org.springframework.samples.petclinic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * PetClinic Spring Boot Application.
 * 
 * In the following implementation we are using
 * - Java 11 (LTS)
 * - Webflux to expose endpoints over HTTP
 * - Swagger3+ (OpenApi) to provide documentation and test client
 * - Azure Cosmos DB with Spring Data Cosmos for reactive support
 * 
 * The API uses a relational-style objects layer (owner->pet->visit) but the underlying data model
 * follows NoSQL best practices with embedded relationships where appropriate.
 * 
 * @author Cedrick Lunven (@clunven) - Original Cassandra version
 * @author Converted to Azure Cosmos DB
 */
@SpringBootApplication
public class PetClinicApplication {

	public static void main(String[] args) {
		SpringApplication.run(PetClinicApplication.class, args);
	}

}
