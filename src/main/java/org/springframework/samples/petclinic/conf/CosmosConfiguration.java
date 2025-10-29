package org.springframework.samples.petclinic.conf;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.azure.cosmos.CosmosClientBuilder;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.spring.data.cosmos.config.AbstractCosmosConfiguration;
import com.azure.spring.data.cosmos.config.CosmosConfig;
import com.azure.spring.data.cosmos.repository.config.EnableCosmosRepositories;
import com.azure.spring.data.cosmos.repository.config.EnableReactiveCosmosRepositories;

/**
 * Configuration class for Azure Cosmos DB connectivity using Spring Data Cosmos.
 * 
 * Uses DefaultAzureCredential for authentication which supports:
 * - Managed Identity (in Azure)
 * - Azure CLI credentials (locally)
 * - Visual Studio Code credentials
 * - Environment variables (AZURE_CLIENT_ID, AZURE_CLIENT_SECRET, AZURE_TENANT_ID)
 * 
 * @author Converted from CassandraConfig
 */
@Configuration
@EnableCosmosRepositories(basePackages = "org.springframework.samples.petclinic")
@EnableReactiveCosmosRepositories(basePackages = "org.springframework.samples.petclinic")
public class CosmosConfiguration extends AbstractCosmosConfiguration {

    @Value("${azure.cosmos.uri}")
    private String uri;

    @Value("${azure.cosmos.database}")
    private String dbName;

    @Bean
    public CosmosClientBuilder getCosmosClientBuilder() {
        return new CosmosClientBuilder()
                .endpoint(uri)
                .credential(new DefaultAzureCredentialBuilder().build());
    }

    @Override
    protected String getDatabaseName() {
        return dbName;
    }

    @Bean
    public CosmosConfig cosmosConfig() {
        return CosmosConfig.builder()
                .enableQueryMetrics(false)
                .build();
    }
}