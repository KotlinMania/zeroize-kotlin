@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.mutptr.cast

/**
 * Zeroizes a flat fixed-size type or struct at [data] using [typeLayoutF].
 *
 * Only zeroizes the contiguous inline bytes of [F] (`sizeOf(typeLayoutF)` bytes)
 * via [volatileSet] followed by [atomicFence]. Must not be used on types owning
 * heap indirections, custom drop handlers, or non-zero niche invariants.
 */
public fun <F> zeroizeFlatType(
    data: MutPtr,
    typeLayoutF: TypeLayout<F> = UnresolvedTypeLayout(),
) {
    val size = sizeOf(typeLayoutF)
    if (data.rawAddress != 0L && size > 0) {
        volatileSet(data.cast(), 0u.toUByte(), size, PrimitiveLayouts.U8)
    }
    atomicFence()
}

/**
 * Zeroizes a flat [Zeroize] object directly and issues a compiler fence.
 */
public fun <F : Zeroize> zeroizeFlatType(data: F) {
    data.zeroize()
    atomicFence()
}
