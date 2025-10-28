#!/bin/bash

export PETCLINIC_ASTRA_ENABLE=false
export CASSANDRA_CONTACT_POINTS="127.0.0.1:9042"
export CASSANDRA_LOCAL_DC="datacenter1"
export CASSANDRA_USER="cassandra"
export CASSANDRA_PASSWORD="cassandra"
export CASSANDRA_KEYSPACE_CQL="CREATE KEYSPACE IF NOT EXISTS spring_petclinic WITH REPLICATION = { 'class' : 'SimpleStrategy', 'replication_factor' : 1 };"

./mvnw spring-boot:run -Dspring-boot.run.profiles=local