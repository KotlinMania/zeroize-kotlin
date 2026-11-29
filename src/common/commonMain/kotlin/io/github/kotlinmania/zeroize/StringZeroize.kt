@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.alloc.ffi.cstr.CString
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

/**
 * Zeroize a [RustAllocString] by zeroizing its backing byte [io.github.kotlinmania.rustlang.alloc.vec.Vec]
 * across its full capacity and truncating its length to zero.
 */
public fun RustAllocString.zeroize() {
    asMutVec().zeroize()
}

/**
 * Zeroize a [CString] by overwriting its native buffer with zeroes before
 * releasing it and leaving an empty single-NUL buffer in place.
 */
public fun CString.zeroize() {
    val byteCount = asBytesWithNul().size
    val rawAddr = asPtr().rawAddress
    if (rawAddr != 0L && byteCount > 0) {
        volatileSet(MutPtr(rawAddr), 0u.toUByte(), byteCount, PrimitiveLayouts.U8)
    }
    val ownedBytes = intoBytesWithNul().toUByteArray()
    ownedBytes.zeroize()
    atomicFence()
}

/**
 * Zeroize a [StringBuilder] by overwriting every character with NUL (`\u0000`),
 * clearing its length to zero, and issuing a compiler fence.
 */
public fun StringBuilder.zeroize() {
    for (i in 0 until length) {
        this[i] = '\u0000'
    }
    clear()
    atomicFence()
}
