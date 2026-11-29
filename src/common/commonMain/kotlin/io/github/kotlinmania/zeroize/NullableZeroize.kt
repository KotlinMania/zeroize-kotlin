@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.RustMutableReference
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.ops.drop.Drop
import io.github.kotlinmania.rustlang.core.ptr.mutptr.cast
import io.github.kotlinmania.rustlang.core.ptr.writeVolatile
import kotlin.jvm.JvmName

/**
 * Zeroize a mutable nullable [Zeroize] cell: zeroize and drop any present value,
 * overwrite the backing storage bytes with zeroes if native-backed, write `null`
 * via [writeVolatile], and issue a compiler fence.
 */
@JvmName("zeroizeNullableRef")
public fun <Z : Zeroize> RustMutableReference<Z?>.zeroize() {
    val current = read()
    if (current != null) {
        current.zeroize()
        write(null)
        if (current is Drop) {
            current.drop()
        }
    }
    if (layout !is UnresolvedTypeLayout && asMutPtr().rawAddress != 0L) {
        val byteLen = sizeOf(layout)
        if (byteLen > 0) {
            volatileSet(asMutPtr().cast(), 0u.toUByte(), byteLen, PrimitiveLayouts.U8)
        }
        writeVolatile(asMutPtr(), null, layout)
    }
    atomicFence()
}

/**
 * Zeroize a nullable [Zeroize] value in place when non-null and issue a
 * compiler fence.
 */
public fun <Z : Zeroize> zeroizeNullable(z: Z?) {
    if (z != null) {
        z.zeroize()
    }
    atomicFence()
}
