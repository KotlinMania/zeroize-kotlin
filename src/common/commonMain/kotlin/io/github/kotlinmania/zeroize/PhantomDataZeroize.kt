package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.core.marker.PhantomData

/**
 * [PhantomData] is always zero-sized, so zeroizing it is a no-op followed by a
 * compiler fence.
 */
public fun <Z> PhantomData<Z>.zeroize() {
    atomicFence()
}
