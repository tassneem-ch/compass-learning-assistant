package com.compass.domain;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConceptGraphTest {

    @Test
    void acceptsAValidChain() {
        Concept a = new Concept("a", "A");
        Concept b = new Concept("b", "B").requires(a);

        ConceptGraph graph = new ConceptGraph().add(a).add(b);

        assertEquals(2, graph.size());
        assertEquals(1, graph.prerequisitesOf("b").size());
        assertEquals("a", graph.prerequisitesOf("b").get(0).id());
    }

    @Test
    void rejectsUnknownPrerequisite() {
        Concept orphan = new Concept("b", "B").requires(new Concept("a", "A"));

        assertThrows(IllegalArgumentException.class, () -> new ConceptGraph().add(orphan));
    }

    @Test
    void rejectsDuplicateConcept() {
        ConceptGraph graph = new ConceptGraph().add(new Concept("a", "A"));

        assertThrows(IllegalArgumentException.class, () -> graph.add(new Concept("a", "Another A")));
    }

    @Test
    void unknownLookupThrows() {
        assertThrows(NoSuchElementException.class, () -> new ConceptGraph().get("missing"));
    }

    @Test
    void aValidGraphPassesTheCycleCheck() {
        Concept a = new Concept("a", "A");
        Concept b = new Concept("b", "B").requires(a);
        Concept c = new Concept("c", "C").requires(b);

        ConceptGraph graph = new ConceptGraph().add(a).add(b).add(c);
        graph.validateAcyclic();

        assertTrue(graph.contains("c"));
    }

    @Test
    void blankNamesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Concept("a", "  "));
    }
}
