package com.github.sjl.handlers.file;

import java.time.Duration;
import java.util.Objects;

/**
 * Evaluated before appending a complete message to a non-empty file.
 * Age is measured from file creation or the last rotation.
 */
@FunctionalInterface
public interface RotationPolicy {
    boolean shouldRotate(long currentBytes, int incomingBytes, Duration age);

    /** A single oversized message is kept intact in its own file. */
    static RotationPolicy maxSize(long bytes) {
        if (bytes <= 0) throw new IllegalArgumentException("Size must be positive");
        return (current, incoming, age) -> current > bytes - incoming;
    }

    /** Rotation happens on the first write at or after the interval. */
    static RotationPolicy every(Duration interval) {
        if (interval.isNegative() || interval.isZero()) {
            throw new IllegalArgumentException("Interval must be positive");
        }
        return (current, incoming, age) -> age.compareTo(interval) >= 0;
    }

    default RotationPolicy or(RotationPolicy other) {
        Objects.requireNonNull(other, "other");
        return (current, incoming, age) -> shouldRotate(current, incoming, age)
                || other.shouldRotate(current, incoming, age);
    }
}
