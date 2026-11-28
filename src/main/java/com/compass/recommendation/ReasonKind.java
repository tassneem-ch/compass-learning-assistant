package com.compass.recommendation;

/** The kind of fact a reason states. Used to merge receipts without repeats. */
public enum ReasonKind {
    MASTERY,
    DECAY,
    GOAL,
    BLOCKING,
    NEW,
    OTHER
}
