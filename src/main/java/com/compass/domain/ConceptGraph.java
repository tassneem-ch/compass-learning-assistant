package com.compass.domain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

/**
 * Directed acyclic graph of concepts.
 *
 * <p>Prerequisites must be added before the concept that depends on them, which
 * makes the graph topologically ordered by construction and keeps the
 * "unlocked" queries cheap and obvious.</p>
 */
public final class ConceptGraph {

    private final Map<String, Concept> concepts = new LinkedHashMap<>();

    public ConceptGraph add(Concept concept) {
        Objects.requireNonNull(concept, "concept");
        if (concepts.containsKey(concept.id())) {
            throw new IllegalArgumentException("Duplicate concept id: " + concept.id());
        }
        for (String prerequisiteId : concept.prerequisiteIds()) {
            if (!concepts.containsKey(prerequisiteId)) {
                throw new IllegalArgumentException(
                        "Concept '" + concept.id() + "' requires unknown prerequisite '" + prerequisiteId
                                + "'. Add the prerequisite first.");
            }
        }
        concepts.put(concept.id(), concept);
        validateAcyclic();
        return this;
    }

    public Concept get(String id) {
        Concept concept = concepts.get(id);
        if (concept == null) {
            throw new NoSuchElementException("Unknown concept: " + id);
        }
        return concept;
    }

    public boolean contains(String id) {
        return concepts.containsKey(id);
    }

    /** Concepts in insertion (topological) order. */
    public Collection<Concept> all() {
        return Collections.unmodifiableCollection(concepts.values());
    }

    public int size() {
        return concepts.size();
    }

    public List<Concept> prerequisitesOf(String id) {
        Concept concept = get(id);
        List<Concept> result = new ArrayList<>(concept.prerequisiteIds().size());
        for (String prerequisiteId : concept.prerequisiteIds()) {
            result.add(get(prerequisiteId));
        }
        return result;
    }

    /**
     * Defensive cycle check. Throws {@link CyclicPrerequisiteException} if the
     * prerequisite relation is not acyclic.
     */
    public void validateAcyclic() {
        Set<String> visited = new HashSet<>();
        Set<String> onStack = new HashSet<>();
        for (String id : concepts.keySet()) {
            visit(id, visited, onStack);
        }
    }

    private void visit(String id, Set<String> visited, Set<String> onStack) {
        if (visited.contains(id)) {
            return;
        }
        if (!onStack.add(id)) {
            throw new CyclicPrerequisiteException("Cyclic prerequisite detected at concept '" + id + "'");
        }
        for (String prerequisiteId : get(id).prerequisiteIds()) {
            visit(prerequisiteId, visited, onStack);
        }
        onStack.remove(id);
        visited.add(id);
    }
}
