# Quick Start Guide - Spring PetClinic Reactive with Cosmos DB

This guide provides simple steps to run the Spring PetClinic Reactive application with Azure Cosmos DB.

## Prerequisites

- Java 11 installed and set as JAVA_HOME
- Node.js (v18+) and npm installed  
- Azure CLI installed and authenticated
- Azure Cosmos DB account provisioned with database created
- Docker installed (optional for development)

## Backend Setup

### 1. Azure Authentication
```bash
# Authenticate with Azure CLI (required for DefaultAzureCredential)
az login --use-device-code

# Verify authentication
az account show
```

### 2. Environment Configuration (Optional)
```bash
# Set environment variables if not using default configuration
export COSMOS_URI=https://your-cosmos-account.documents.azure.com:443/
export COSMOS_DATABASE=your-database-name

# Alternatively, these can be set in application-cosmos.properties
```

### 3. Start the Spring Boot Backend
```bash
cd /home/theovk/cassandra-conversion/spring-petclinic-reactive

# Start with cosmos profile
mvn spring-boot:run -Dspring-boot.run.profiles=cosmos
```

**Or using the Maven wrapper:**
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=cosmos
```

The backend will be available at: **http://localhost:9966**

Test it: `curl http://localhost:9966/petclinic/api/owners`

## Frontend Setup

### 1. Navigate to Angular Directory
```bash
cd /home/theovk/cassandra-conversion/spring-petclinic-reactive/spring-petclinic-angular
```

### 2. Install Dependencies (one-time setup)
```bash
npm install --legacy-peer-deps
npm install @angular/cli@16.2.0 --save-dev
```

### 3. Build the Application
```bash
npm run build
```

### 4. Start the Development Server
```bash
# Start in background
nohup ng serve --port 4200 > angular.log 2>&1 &

# Or start in foreground
ng serve --port 4200
```

The frontend will be available at: **http://localhost:4200**

## Verification

1. **Backend**: http://localhost:9966/petclinic/api/owners should return data from Cosmos DB
2. **Frontend**: http://localhost:4200 should show the Pet Clinic UI with Cosmos DB data
3. **Azure Portal**: Check your Cosmos DB account for data containers and documents
4. Check logs: `tail -f spring-petclinic-angular/angular.log` for Angular startup

## Troubleshooting

### Authentication Issues
- **DefaultAzureCredential fails**: Ensure you're logged in with `az login --use-device-code`
- **Access denied**: Check your Azure permissions for the Cosmos DB account
- **Connection timeout**: Verify Cosmos DB firewall settings allow your IP
- **Credential chain**: DefaultAzureCredential tries: Environment → Managed Identity → Azure CLI → etc.

### Backend Issues
- **Application won't start**: Check Maven dependencies are correctly resolved
- **Version conflicts**: Ensure all reactor-netty and netty version overrides are in place
- **Connection refused**: Verify Cosmos DB URI and database name in configuration
- **Verify Java 11**: `java -version`
- **Check Maven**: `mvn --version`

### Frontend Issues
- Check Angular CLI version: `npm run ng -- version`
- View build logs: `tail -f angular.log`
- Clear cache: `npm cache clean --force`
- **Port conflicts**: Ensure port 4200 is available

### Cosmos DB Issues
- **Database not found**: Ensure the database exists in your Cosmos DB account
- **Container not found**: Containers are created automatically by the application
- **Request rate too large (429)**: Increase RU/s throughput or implement retry logic
- **Partition key issues**: Verify partition key strategy in entity definitions

## Quick Commands Summary

```bash
# Start everything (run in separate terminals or as background processes)

# Terminal 1 - Authenticate with Azure
az login --use-device-code

# Terminal 2 - Start Backend
cd /home/theovk/cassandra-conversion/spring-petclinic-reactive
mvn spring-boot:run -Dspring-boot.run.profiles=cosmos

# Terminal 3 - Start Frontend
cd /home/theovk/cassandra-conversion/spring-petclinic-reactive/spring-petclinic-angular
ng serve --port 4200
```

## Complete Fresh Setup Process

If starting completely fresh:

1. **Install Prerequisites**:
   ```bash
   # Install Java 11
   sudo apt install openjdk-11-jdk
   sudo update-alternatives --set java /usr/lib/jvm/java-11-openjdk-amd64/bin/java
   
   # Install Node.js and npm (if not already installed)
   # Install Azure CLI (if not already installed)
   curl -sL https://aka.ms/InstallAzureCLIDeb | sudo bash
   ```

2. **Azure Setup**:
   ```bash
   # Login to Azure
   az login --use-device-code
   
   # Set subscription if you have multiple
   az account set --subscription "Your Subscription Name"
   ```

3. **Start Backend**:
   ```bash
   cd /home/theovk/cassandra-conversion/spring-petclinic-reactive
   mvn spring-boot:run -Dspring-boot.run.profiles=cosmos
   ```

4. **Start Frontend** (in new terminal):
   ```bash
   cd /home/theovk/cassandra-conversion/spring-petclinic-reactive/spring-petclinic-angular
   ng serve --port 4200
   ```

5. **Access Applications**:
   - Frontend: http://localhost:4200
   - Backend API: http://localhost:9966/petclinic/api/owners
   - Azure Portal: Monitor your Cosmos DB through the Azure portal

## Configuration Details

### Application Properties
The application uses the following configuration for Cosmos DB:

```properties
# application-cosmos.properties
azure.cosmos.uri=${COSMOS_URI:https://your-cosmos-account.documents.azure.com:443/}
azure.cosmos.database=${COSMOS_DATABASE:your-database-name}
```

### Authentication
- Uses **DefaultAzureCredential** which automatically tries multiple authentication methods
- Requires Azure CLI login for local development
- Supports managed identity for Azure-hosted applications
- Falls back to environment variables if CLI auth is unavailable

### Data Storage
- **Containers**: Automatically created for owners, pets, visits, and vets
- **Partition Strategy**: Optimized for query patterns in the pet clinic application
- **Consistency**: Uses eventual consistency for optimal performance
- **Indexing**: Automatic indexing enabled for all properties

## Performance Monitoring

### Azure Portal Metrics
- Monitor Request Units (RU) consumption
- Check for throttling (429 errors)
- Review query performance metrics
- Monitor container throughput

### Application Logs
```bash
# View application logs
tail -f nohup.out

# Monitor specific log levels
grep "ERROR\|WARN" nohup.out

# Check Cosmos DB connection logs
grep "cosmos" nohup.out
```

## Notes

- **Backend uses Azure Cosmos DB** (cloud service)
- **No local database required** - Cosmos DB is fully managed
- **Automatic scaling** available based on throughput requirements
- **Global distribution** can be enabled for multi-region deployments
- **Angular CLI 16.2.0** is required (matches Angular 16.2.1 in project)
- **The `--legacy-peer-deps` flag** resolves npm dependency conflicts
- **Frontend build** takes ~30-60 seconds on first run
- **Data persistence** - all data is stored permanently in Cosmos DB
- **Backup and restore** capabilities available through Azure portal

## Advanced Configuration

### Custom Cosmos DB Settings
```properties
# Additional Cosmos DB configuration options
azure.cosmos.populate-query-metrics=true
azure.cosmos.enable-multiple-write-locations=false
azure.cosmos.preferred-regions=East US,West US
azure.cosmos.consistency-level=SESSION
```

### Development vs Production
- **Development**: Use Azure CLI authentication
- **Production**: Use managed identity or service principal
- **Testing**: Consider using Cosmos DB emulator for local testing
- **Staging**: Use separate Cosmos DB account/database for staging environment