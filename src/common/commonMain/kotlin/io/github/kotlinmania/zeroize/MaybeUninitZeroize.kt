@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.core.mem.AddressableArrayLocal
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.mem.sizeOf

/**
 * Zeroize a [MaybeUninit] cell by filling its memory with zero bytes via
 * [volatileSet] and issuing a compiler fence.
 *
 * Note that this ignores any validity invariants that [Z] might have when
 * initialized, because [MaybeUninit] removes initialization invariants.
 */
public fun <Z> MaybeUninit<Z>.zeroize(typeLayoutZ: TypeLayout<Z> = UnresolvedTypeLayout()) {
    if (typeLayoutZ !is UnresolvedTypeLayout && typeLayoutZ.sizeBytes > 0L) {
        val byteLen = sizeOf(typeLayoutZ)
        val zeroBuf = ByteArray(byteLen)
        if (byteLen > 0) {
            val local = AddressableArrayLocal.fromByteArray(zeroBuf)
            volatileSet(local.asMutPtr(), 0.toByte(), byteLen, PrimitiveLayouts.I8)
        }
        val zeroVal = typeLayoutZ.readBytes(zeroBuf, 0)
        write(zeroVal)
    } else {
        value = null
    }
    atomicFence()
}

/**
 * Zeroize a slice of [MaybeUninit] values by filling every element with zero
 * bytes via [volatileSet] and issuing a compiler fence.
 */
public fun <Z> List<MaybeUninit<Z>>.zeroize(typeLayoutZ: TypeLayout<Z> = UnresolvedTypeLayout()) {
    if (typeLayoutZ !is UnresolvedTypeLayout && typeLayoutZ.sizeBytes > 0L) {
        val elemBytes = sizeOf(typeLayoutZ)
        val totalBytes = size.toLong() * elemBytes.toLong()
        check(totalBytes <= Int.MAX_VALUE.toLong())
    }
    for (elem in this) {
        elem.zeroize(typeLayoutZ)
    }
    atomicFence()
}

/**
 * Zeroize an array of [MaybeUninit] values by filling every element with zero
 * bytes and issuing a compiler fence.
 */
public fun <Z> Array<MaybeUninit<Z>>.zeroize(typeLayoutZ: TypeLayout<Z> = UnresolvedTypeLayout()) {
    if (typeLayoutZ !is UnresolvedTypeLayout && typeLayoutZ.sizeBytes > 0L) {
        val elemBytes = sizeOf(typeLayoutZ)
        val totalBytes = size.toLong() * elemBytes.toLong()
        check(totalBytes <= Int.MAX_VALUE.toLong())
    }
    for (elem in this) {
        elem.zeroize(typeLayoutZ)
    }
    atomicFence()
}
