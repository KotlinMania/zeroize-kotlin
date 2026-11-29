@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.alloc.boxed.Box
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.alloc.Allocator
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.ops.drop.Drop
import io.github.kotlinmania.rustlang.core.ptr.mutptr.cast
import kotlin.jvm.JvmName

/**
 * Best-effort zeroization for [Vec]: zeroizes all initialized elements, clears
 * the vector (dropping initialized elements), zeroes the entire backing spare
 * capacity when a [typeLayoutZ] (or native buffer) is present, and issues a
 * compiler fence.
 */
public fun <Z : Zeroize, A : Allocator> Vec<Z, A>.zeroize(typeLayoutZ: TypeLayout<Z> = UnresolvedTypeLayout()) {
    val initializedCount = len()
    val nativeElem = typeLayoutZ !is UnresolvedTypeLayout && typeLayoutZ.sizeBytes > 0L
    for (i in 0 until initializedCount) {
        val elem = get(i)
        elem.zeroize()
        set(i, elem)
        if (nativeElem && elem is Drop) {
            elem.drop()
        }
    }
    clear()
    if (nativeElem) {
        val cap = capacity()
        val ptr = asMutPtr()
        if (ptr.rawAddress != 0L && cap > 0) {
            val elemBytes = sizeOf(typeLayoutZ)
            val totalBytes = cap.toLong() * elemBytes.toLong()
            check(totalBytes <= Int.MAX_VALUE.toLong())
            volatileSet(ptr.cast(), 0u.toUByte(), totalBytes.toInt(), PrimitiveLayouts.U8)
        }
    }
    atomicFence()
}

/**
 * Zeroize a scalar [Vec] by clearing its length and filling its entire backing
 * capacity with [zeroValue] via [volatileSet] followed by a compiler fence.
 */
public fun <T, A : Allocator> Vec<T, A>.zeroizeScalarVec(
    zeroValue: T,
    typeLayoutT: TypeLayout<T>,
) {
    val initializedCount = len()
    for (i in 0 until initializedCount) {
        set(i, zeroValue)
    }
    clear()
    val cap = capacity()
    val ptr = asMutPtr()
    if (ptr.rawAddress != 0L && cap > 0 && typeLayoutT.sizeBytes > 0L) {
        check(cap <= Int.MAX_VALUE)
        volatileSet(ptr, zeroValue, cap, typeLayoutT)
    }
    atomicFence()
}

/** Zeroize a [Vec] of [UByte] across its entire capacity and truncate to length 0. */
@JvmName("zeroizeUByteVec")
public fun <A : Allocator> Vec<UByte, A>.zeroize() {
    zeroizeScalarVec(0u.toUByte(), PrimitiveLayouts.U8)
}

/** Zeroize a [Vec] of [Byte] across its entire capacity and truncate to length 0. */
@JvmName("zeroizeByteVec")
public fun <A : Allocator> Vec<Byte, A>.zeroize() {
    zeroizeScalarVec(0.toByte(), PrimitiveLayouts.I8)
}

/** Zeroize a [Vec] of [Int] across its entire capacity and truncate to length 0. */
@JvmName("zeroizeIntVec")
public fun <A : Allocator> Vec<Int, A>.zeroize() {
    zeroizeScalarVec(0, PrimitiveLayouts.I32)
}

/** Zeroize a [Vec] of [Long] across its entire capacity and truncate to length 0. */
@JvmName("zeroizeLongVec")
public fun <A : Allocator> Vec<Long, A>.zeroize() {
    zeroizeScalarVec(0L, PrimitiveLayouts.I64)
}

/** Zeroize a [Vec] of [ULong] across its entire capacity and truncate to length 0. */
@JvmName("zeroizeULongVec")
public fun <A : Allocator> Vec<ULong, A>.zeroize() {
    zeroizeScalarVec(0uL, PrimitiveLayouts.U64)
}

/**
 * Zeroize all owned [Zeroize] elements in this [MutableList] and clear the list,
 * followed by a compiler fence.
 */
public fun <Z : Zeroize> MutableList<Z>.zeroize() {
    for (element in this) {
        element.zeroize()
    }
    clear()
    atomicFence()
}

private fun <T, A : Allocator> Box<T, A>.writeBackBoxValue(updated: T) {
    val carrier = Box.cloneFromRefIn(updated, Box.allocator(this))
    cloneFrom(carrier)
}

/**
 * Zeroize the boxed [Zeroize] value inside this [Box].
 */
public fun <Z : Zeroize, A : Allocator> Box<Z, A>.zeroize() {
    val inner = asMut()
    inner.zeroize()
    writeBackBoxValue(inner)
    atomicFence()
}

/**
 * Zeroize a boxed [ByteArray] slice in place without reallocation.
 */
@JvmName("zeroizeBoxedByteArray")
public fun <A : Allocator> Box<ByteArray, A>.zeroize() {
    val arr = asMut()
    arr.zeroize()
    writeBackBoxValue(arr)
    atomicFence()
}

/**
 * Zeroize a boxed [UByteArray] slice in place without reallocation.
 */
@JvmName("zeroizeBoxedUByteArray")
public fun <A : Allocator> Box<UByteArray, A>.zeroize() {
    val arr = asMut()
    arr.zeroize()
    writeBackBoxValue(arr)
    atomicFence()
}

/**
 * Zeroize a boxed slice of [Zeroize] elements in place without reallocation.
 */
@JvmName("zeroizeBoxedSlice")
public fun <Z : Zeroize, A : Allocator> Box<List<Z>, A>.zeroize() {
    val list = asMut()
    list.iterator().zeroize()
    writeBackBoxValue(list)
}

/**
 * Zeroize a boxed [RustAllocString] in place.
 */
@JvmName("zeroizeBoxedStr")
public fun <A : Allocator> Box<RustAllocString, A>.zeroize() {
    val str = asMut()
    str.zeroize()
    writeBackBoxValue(str)
}
