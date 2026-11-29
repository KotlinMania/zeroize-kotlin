package io.github.kotlinmania.zeroize

/**
 * Fallible interface for representing cases where zeroization may or may not
 * be possible, such as shared reference-counted allocations where zeroization
 * succeeds only when the caller holds the unique reference.
 */
public interface TryZeroize {
    /**
     * Try to zero out this object from memory using volatile writes and
     * compiler fences so the zeroization operation is not optimized away.
     */
    public fun tryZeroize(): Boolean
}
