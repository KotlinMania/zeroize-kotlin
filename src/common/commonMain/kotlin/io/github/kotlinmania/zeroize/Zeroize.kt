@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.core.mem.RustMutableReference
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.UnresolvedTypeLayout
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.mutptr.add
import io.github.kotlinmania.rustlang.core.ptr.writeVolatile
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering
import io.github.kotlinmania.rustlang.core.sync.atomic.compilerFence

/**
 * Securely zero memory with a simple [Zeroize] trait built on portable volatile
 * writes and sequential-consistency compiler fences so zeroing operations are
 * not optimized away.
 *
 * ## About
 *
 * Zeroing memory securely is hard because compilers optimize for performance and
 * routinely eliminate dead stores. Rather than relying on ad-hoc tricks, this
 * library pairs [writeVolatile] with [compilerFence] using [Ordering.SeqCst]
 * ordering across scalar cells, slices, growable buffers, and wrapper types.
 *
 * - No insecure fallbacks
 * - Portable across JVM, Android, Native, JS, Wasm, and Swift Export targets
 * - [DefaultIsZeroes] marker trait for value types whose default value is all zeroes
 * - [Zeroizing] RAII wrapper that zeroizes its contents on [Zeroizing.drop] / [Zeroizing.close]
 *
 * ## Guarantees
 *
 * 1. The zeroing write passes through volatile memory operations + a sequential
 *    consistency compiler fence so the store is not eliminated as dead code.
 * 2. Subsequent reads observe the zeroed values.
 *
 * Note that copies created prior to zeroization (for example via buffer
 * reallocation before capacity was reserved) cannot be retroactively erased;
 * pre-size growable buffers up front whenever possible.
 */
public interface Zeroize {
    /**
     * Zero out this object from memory using volatile writes and compiler
     * fences so the zeroization operation is not optimized away.
     */
    public fun zeroize()
}

/**
 * Issue a sequential-consistency compiler fence to prevent memory accesses from
 * being reordered before zeroization completes.
 */
public fun atomicFence() {
    compilerFence(Ordering.SeqCst)
}

/**
 * Perform a volatile write of [src] to the destination pointer [dst] using [typeLayoutT].
 */
public fun <T> volatileWrite(
    dst: MutPtr,
    src: T,
    typeLayoutT: TypeLayout<T> = UnresolvedTypeLayout(),
) {
    writeVolatile(dst, src, typeLayoutT)
}

/**
 * Perform a volatile write of [src] into the mutable reference [dst].
 */
public fun <T> volatileWrite(
    dst: RustMutableReference<T>,
    src: T,
) {
    writeVolatile(dst.asMutPtr(), src, dst.layout)
}

/**
 * Execute [block] and issue a sequential-consistency compiler fence before returning.
 */
public fun <T> volatileWrite(block: () -> T): T {
    val result = block()
    atomicFence()
    return result
}

/**
 * Perform a volatile memory-fill operation writing [count] contiguous elements
 * of [src] starting at [dst].
 */
public fun <T> volatileSet(
    dst: MutPtr,
    src: T,
    count: Int,
    typeLayoutT: TypeLayout<T> = UnresolvedTypeLayout(),
) {
    for (i in 0 until count) {
        val ptr = dst.add(i, typeLayoutT)
        writeVolatile(ptr, src, typeLayoutT)
    }
}

/**
 * Fill every element of this array with [value] and issue a compiler fence.
 */
public fun <T> Array<T>.volatileSet(value: T) {
    fill(value)
    atomicFence()
}
