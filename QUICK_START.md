# Quick Start Guide - Spring PetClinic Reactive

This guide provides simple steps to run the Spring PetClinic Reactive application with local Cassandra.

## Prerequisites

- Java 11 installed and set as JAVA_HOME
- Node.js (v18+) and npm installed
- Cassandra V5.0.2 running locally on port 9042

## Backend Setup

### 1. Start Cassandra (if not already running)
```bash
# Navigate to your Cassandra installation directory
cd /home/theovk/cassandra-conversion/cassandra
./bin/cassandra -f
```

### 2. Start the Spring Boot Backend
```bash
cd /home/theovk/cassandra-conversion/spring-petclinic-reactive

# Use the provided startup script
./start-backend.sh
```

**Or manually with environment variables:**
```bash
export PETCLINIC_ASTRA_ENABLE=false
export CASSANDRA_CONTACT_POINTS="127.0.0.1:9042"
export CASSANDRA_LOCAL_DC="datacenter1"
export CASSANDRA_USER="cassandra"
export CASSANDRA_PASSWORD="cassandra"
export CASSANDRA_KEYSPACE_CQL="CREATE KEYSPACE IF NOT EXISTS spring_petclinic WITH REPLICATION = { 'class' : 'SimpleStrategy', 'replication_factor' : 1 };"

./mvnw spring-boot:run -Dspring-boot.run.profiles=local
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

1. **Backend**: http://localhost:9966/petclinic/api/owners should return `[]`
2. **Frontend**: http://localhost:4200 should show the Pet Clinic UI
3. Check logs: `tail -f spring-petclinic-angular/angular.log` for Angular startup

## Troubleshooting

### Backend Issues
- Ensure Cassandra is running: `ps aux | grep cassandra`
- Check backend is running: `ps aux | grep spring-boot`
- Verify Java 11: `java -version`

### Frontend Issues
- Check Angular CLI version: `npm run ng -- version`
- View build logs: `tail -f angular.log`
- Clear cache: `npm cache clean --force`

## Quick Commands Summary

```bash
# Start everything (run in separate terminals)

# Terminal 1 - Cassandra (if needed)
cd /home/theovk/cassandra-conversion/cassandra && ./bin/cassandra -f

# Terminal 2 - Backend
cd /home/theovk/cassandra-conversion/spring-petclinic-reactive && ./start-backend.sh

# Terminal 3 - Frontend
cd /home/theovk/cassandra-conversion/spring-petclinic-reactive/spring-petclinic-angular
ng serve --port 4200
```

## Notes

- Backend uses **local Cassandra** (not Astra DB)
- Angular CLI 16.2.0 is required (matches Angular 16.2.1 in project)
- The `--legacy-peer-deps` flag resolves npm dependency conflicts
- Frontend build takes ~30-60 seconds on first run