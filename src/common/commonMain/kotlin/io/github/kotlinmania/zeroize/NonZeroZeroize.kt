@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.core.I128
import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.mem.RustMutableReference
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroI128Inner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroI16Inner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroI32Inner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroI64Inner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroI8Inner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroIsizeInner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroU128Inner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroU16Inner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroU32Inner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroU64Inner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroU8Inner
import io.github.kotlinmania.rustlang.core.num.nichetypes.NonZeroUsizeInner
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZero
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI128
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI16
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI32
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI64
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroI8
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroIsize
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU128
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU16
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU64
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU8
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import kotlin.jvm.JvmName

/** Overwrite a mutable [NonZeroI8] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroI8ClassRef")
public fun RustMutableReference<NonZeroI8>.zeroize() {
    volatileWrite(this, NonZeroI8(1))
    atomicFence()
}

/** Overwrite a mutable `NonZero<Byte, NonZeroI8Inner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroI8Ref")
public fun RustMutableReference<NonZero<Byte, NonZeroI8Inner>>.zeroize() {
    val one = NonZero.new<NonZeroI8Inner, Byte>(1) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Overwrite a mutable [NonZeroI16] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroI16ClassRef")
public fun RustMutableReference<NonZeroI16>.zeroize() {
    volatileWrite(this, NonZeroI16(1))
    atomicFence()
}

/** Overwrite a mutable `NonZero<Short, NonZeroI16Inner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroI16Ref")
public fun RustMutableReference<NonZero<Short, NonZeroI16Inner>>.zeroize() {
    val one = NonZero.new<NonZeroI16Inner, Short>(1) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Overwrite a mutable [NonZeroI32] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroI32ClassRef")
public fun RustMutableReference<NonZeroI32>.zeroize() {
    volatileWrite(this, NonZeroI32(1))
    atomicFence()
}

/** Overwrite a mutable `NonZero<Int, NonZeroI32Inner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroI32Ref")
public fun RustMutableReference<NonZero<Int, NonZeroI32Inner>>.zeroize() {
    val one = NonZero.new<NonZeroI32Inner, Int>(1) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Overwrite a mutable [NonZeroI64] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroI64ClassRef")
public fun RustMutableReference<NonZeroI64>.zeroize() {
    volatileWrite(this, NonZeroI64(1L))
    atomicFence()
}

/** Overwrite a mutable `NonZero<Long, NonZeroI64Inner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroI64Ref")
public fun RustMutableReference<NonZero<Long, NonZeroI64Inner>>.zeroize() {
    val one = NonZero.new<NonZeroI64Inner, Long>(1L) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Overwrite a mutable [NonZeroI128] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroI128ClassRef")
public fun RustMutableReference<NonZeroI128>.zeroize() {
    volatileWrite(this, NonZeroI128(I128.ONE))
    atomicFence()
}

/** Overwrite a mutable `NonZero<I128, NonZeroI128Inner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroI128Ref")
public fun RustMutableReference<NonZero<I128, NonZeroI128Inner>>.zeroize() {
    val one = NonZero.new<NonZeroI128Inner, I128>(I128.ONE) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Overwrite a mutable [NonZeroIsize] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroIsizeClassRef")
public fun RustMutableReference<NonZeroIsize>.zeroize() {
    volatileWrite(this, NonZeroIsize(1))
    atomicFence()
}

/** Overwrite a mutable `NonZero<Int, NonZeroIsizeInner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroIsizeRef")
public fun RustMutableReference<NonZero<Int, NonZeroIsizeInner>>.zeroize() {
    val one = NonZero.new<NonZeroIsizeInner, Int>(1) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Overwrite a mutable [NonZeroU8] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroU8ClassRef")
public fun RustMutableReference<NonZeroU8>.zeroize() {
    volatileWrite(this, NonZeroU8(NonZeroU8Inner(1u)))
    atomicFence()
}

/** Overwrite a mutable `NonZero<UByte, NonZeroU8Inner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroU8Ref")
public fun RustMutableReference<NonZero<UByte, NonZeroU8Inner>>.zeroize() {
    val one = NonZero.new<NonZeroU8Inner, UByte>(1u) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Overwrite a mutable [NonZeroU16] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroU16ClassRef")
public fun RustMutableReference<NonZeroU16>.zeroize() {
    volatileWrite(this, NonZeroU16(NonZeroU16Inner(1u)))
    atomicFence()
}

/** Overwrite a mutable `NonZero<UShort, NonZeroU16Inner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroU16Ref")
public fun RustMutableReference<NonZero<UShort, NonZeroU16Inner>>.zeroize() {
    val one = NonZero.new<NonZeroU16Inner, UShort>(1u) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Overwrite a mutable [NonZeroU32] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroU32ClassRef")
public fun RustMutableReference<NonZeroU32>.zeroize() {
    volatileWrite(this, NonZeroU32(NonZeroU32Inner(1u)))
    atomicFence()
}

/** Overwrite a mutable `NonZero<UInt, NonZeroU32Inner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroU32Ref")
public fun RustMutableReference<NonZero<UInt, NonZeroU32Inner>>.zeroize() {
    val one = NonZero.new<NonZeroU32Inner, UInt>(1u) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Overwrite a mutable [NonZeroU64] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroU64ClassRef")
public fun RustMutableReference<NonZeroU64>.zeroize() {
    volatileWrite(this, NonZeroU64(NonZeroU64Inner(1uL)))
    atomicFence()
}

/** Overwrite a mutable `NonZero<ULong, NonZeroU64Inner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroU64Ref")
public fun RustMutableReference<NonZero<ULong, NonZeroU64Inner>>.zeroize() {
    val one = NonZero.new<NonZeroU64Inner, ULong>(1uL) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Overwrite a mutable [NonZeroU128] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroU128ClassRef")
public fun RustMutableReference<NonZeroU128>.zeroize() {
    volatileWrite(this, NonZeroU128(U128.ONE))
    atomicFence()
}

/** Overwrite a mutable `NonZero<U128, NonZeroU128Inner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroU128Ref")
public fun RustMutableReference<NonZero<U128, NonZeroU128Inner>>.zeroize() {
    val one = NonZero.new<NonZeroU128Inner, U128>(U128.ONE) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Overwrite a mutable [NonZeroUsize] reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroUsizeClassRef")
public fun RustMutableReference<NonZeroUsize>.zeroize() {
    volatileWrite(this, NonZeroUsize(1))
    atomicFence()
}

/** Overwrite a mutable `NonZero<Int, NonZeroUsizeInner>` reference with `1` via volatile write and compiler fence. */
@JvmName("zeroizeNonZeroUsizeRef")
public fun RustMutableReference<NonZero<Int, NonZeroUsizeInner>>.zeroize() {
    val one = NonZero.new<NonZeroUsizeInner, Int>(1) ?: error("unreachable")
    volatileWrite(this, one)
    atomicFence()
}

/** Zeroize the inner [Zeroize] value of a [Wrapping] wrapper. */
public fun <Z : Zeroize> Wrapping<Z>.zeroize() {
    value.zeroize()
}
