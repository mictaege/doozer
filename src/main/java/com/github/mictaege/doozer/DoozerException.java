package com.github.mictaege.doozer;

/** Sealed hierarchy for doozer's own runtime exceptions. */
public sealed class DoozerException extends RuntimeException {

    private DoozerException(final String message, final Throwable cause) {
        super(message, cause);
    }

    /** Thrown when object creation via the supplier fails. */
    public static final class ObjectCreationException extends DoozerException {
        public ObjectCreationException(final String message, final Throwable cause) {
            super(message, cause);
        }
    }

    /** Thrown when applying a modifier to the object fails. */
    public static final class ObjectModificationException extends DoozerException {
        public ObjectModificationException(final String message, final Throwable cause) {
            super(message, cause);
        }
    }
}
