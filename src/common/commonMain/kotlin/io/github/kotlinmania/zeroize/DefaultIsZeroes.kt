package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.core.marker.Copy
import io.github.kotlinmania.rustlang.core.mem.RustMutableReference
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

/**
 * Marker interface for copyable types whose default value is the desired
 * zeroization result.
 */
public interface DefaultIsZeroes : Copy

/**
 * Zeroize a mutable reference to a [DefaultIsZeroes] value by overwriting it
 * with [defaultValue] via a volatile write followed by a compiler fence.
 */
public fun <Z : DefaultIsZeroes> RustMutableReference<Z>.zeroize(defaultValue: Z) {
    volatileWrite(this, defaultValue)
    atomicFence()
}

/**
 * Zeroize a [DefaultIsZeroes] destination pointer [dst] by writing
 * [defaultValue] via [volatileWrite] followed by a compiler fence.
 */
public fun <Z : DefaultIsZeroes> zeroizeWithDefault(
    dst: MutPtr,
    defaultValue: Z,
    typeLayoutZ: TypeLayout<Z>,
) {
    volatileWrite(dst, defaultValue, typeLayoutZ)
    atomicFence()
}

/**
 * Zeroize an array of [DefaultIsZeroes] elements by overwriting every slot with
 * [defaultValue] followed by a compiler fence.
 */
public fun <Z : DefaultIsZeroes> Array<Z>.zeroizeDefaultIsZeroes(defaultValue: Z) {
    fill(defaultValue)
    atomicFence()
}

/**
 * Zeroize a mutable list of [DefaultIsZeroes] elements in place by overwriting
 * every slot with [defaultValue] followed by a compiler fence.
 */
public fun <Z : DefaultIsZeroes> MutableList<Z>.zeroizeDefaultIsZeroes(defaultValue: Z) {
    for (i in indices) {
        this[i] = defaultValue
    }
    atomicFence()
}
