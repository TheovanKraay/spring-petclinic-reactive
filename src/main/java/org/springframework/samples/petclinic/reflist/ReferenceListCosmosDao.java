package org.springframework.samples.petclinic.reflist;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import reactor.core.publisher.Mono;

/**
 * Simple in-memory implementation for reference lists.
 * This replaces the Cassandra-based ReferenceListReactiveDao for storing pet types and vet specialties.
 */
@Component
public class ReferenceListCosmosDao {
    
    private final Map<String, Set<String>> referenceLists = new ConcurrentHashMap<>();
    
    /**
     * Save a complete reference list.
     */
    public Mono<Void> saveList(String listName, Set<String> values) {
        return Mono.fromRunnable(() -> referenceLists.put(listName, values));
    }
    
    /**
     * Find a reference list by name.
     */
    public Mono<Set<String>> findReferenceList(String listName) {
        return Mono.fromSupplier(() -> referenceLists.getOrDefault(listName, Set.of()));
    }
    
    /**
     * Add a value to a reference list.
     */
    public Mono<String> addToReferenceList(String listName, String value) {
        return Mono.fromSupplier(() -> {
            Set<String> currentList = referenceLists.computeIfAbsent(listName, k -> ConcurrentHashMap.newKeySet());
            currentList.add(value);
            return value;
        });
    }
    
    /**
     * Remove a value from a reference list.
     */
    public Mono<Void> removeFromReferenceList(String listName, String value) {
        return Mono.fromRunnable(() -> {
            Set<String> currentList = referenceLists.get(listName);
            if (currentList != null) {
                currentList.remove(value);
            }
        });
    }
}