package com.compass.domain;

/**
 * Thrown when a prerequisite chain loops back on itself.
 *
 * <p>With the current insertion rule (a prerequisite must already exist) a
 * cycle cannot be built through {@link ConceptGraph#add}. The check is kept as
 * a defensive invariant for future deserialization.</p>
 */
public class CyclicPrerequisiteException extends RuntimeException {

    public CyclicPrerequisiteException(String message) {
        super(message);
    }
}
