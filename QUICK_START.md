# Quick Start Guide - Spring PetClinic Reactive

This guide provides simple steps to run the Spring PetClinic Reactive application with local Cassandra.

## Prerequisites

- Java 11 installed and set as JAVA_HOME
- Node.js (v18+) and npm installed  
- Cassandra V5.0.2 running locally on port 9042
- Docker installed (recommended for CQLSH with Python 3.12)

## Backend Setup

### 1. Start Cassandra (if not already running)
```bash
# Navigate to your Cassandra installation directory
cd /home/theovk/cassandra-conversion/cassandra

# Start Cassandra as a background process (must use -R flag to run as root)
sudo -u theovk ./bin/cassandra -R &

# Or if running as root directly:
# ./bin/cassandra -R &

# Wait for startup (takes ~30-60 seconds)
sleep 30

# Verify Cassandra is running
ps aux | grep cassandra
```

### 2. Connect to CQLSH (Optional - for database queries)

**Option A: Using Docker (Recommended - works with any Python version)**
```bash
# Connect using Docker (requires Docker installed)
docker run -it --rm --network host cassandra:5.0 cqlsh 127.0.0.1 9042

# Once connected, you can run queries like:
# DESCRIBE KEYSPACES;
# USE spring_petclinic;
# DESCRIBE TABLES;
# SELECT * FROM petclinic_owner;
```

**Option B: Local CQLSH (requires Python 3.6-3.11)**
```bash
# In a new terminal, connect to Cassandra Query Shell
cd /home/theovk/cassandra-conversion/cassandra

# Connect to the local Cassandra instance
./bin/cqlsh 127.0.0.1 9042

# If you get Python version error with Python 3.12:
# Install Python 3.11: sudo apt install python3.11
# Then try: python3.11 bin/cqlsh.py 127.0.0.1 9042
```

**Note**: If you have Python 3.12, use the Docker option (Option A) as it's simpler and more reliable.

### 3. Start the Spring Boot Backend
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

### Cassandra Issues
- **Cassandra won't start as root**: Use `./bin/cassandra -R &` to force running as root
- **Port 7199 already in use**: This is normal for JMX port conflicts, Cassandra will still work on port 9042
- **CQLSH Python error**: 
  - With Python 3.12: Use Docker: `docker run -it --rm --network host cassandra:5.0 cqlsh 127.0.0.1 9042`
  - Or install Python 3.11: `sudo apt install python3.11`
- **Cassandra not starting**: Check if port 9042 is available: `sudo lsof -i :9042`
- **Connection refused**: Ensure Cassandra is running: `ps aux | grep cassandra`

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
# Start everything (run in separate terminals or as background processes)

# Terminal 1 - Start Cassandra
cd /home/theovk/cassandra-conversion/cassandra
sudo -u theovk ./bin/cassandra -R &
# Wait ~30 seconds for startup

# Terminal 2 - Connect to CQLSH (optional)
docker run -it --rm --network host cassandra:5.0 cqlsh 127.0.0.1 9042

# Terminal 3 - Start Backend
cd /home/theovk/cassandra-conversion/spring-petclinic-reactive
./start-backend.sh

# Terminal 4 - Start Frontend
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
   # Install Docker (if not already installed) for CQLSH
   ```

2. **Start Cassandra**:
   ```bash
   cd /home/theovk/cassandra-conversion/cassandra
   sudo -u theovk ./bin/cassandra -R &
   sleep 30  # Wait for startup
   ```

3. **Start Backend**:
   ```bash
   cd /home/theovk/cassandra-conversion/spring-petclinic-reactive
   ./start-backend.sh
   ```

4. **Start Frontend** (in new terminal):
   ```bash
   cd /home/theovk/cassandra-conversion/spring-petclinic-reactive/spring-petclinic-angular
   ng serve --port 4200
   ```

5. **Access Applications**:
   - Frontend: http://localhost:4200
   - Backend API: http://localhost:9966/petclinic/api/owners
   - CQLSH: `docker run -it --rm --network host cassandra:5.0 cqlsh 127.0.0.1 9042`

## Notes

- Backend uses **local Cassandra** (not Astra DB)
- Angular CLI 16.2.0 is required (matches Angular 16.2.1 in project)
- The `--legacy-peer-deps` flag resolves npm dependency conflicts
- Frontend build takes ~30-60 seconds on first run