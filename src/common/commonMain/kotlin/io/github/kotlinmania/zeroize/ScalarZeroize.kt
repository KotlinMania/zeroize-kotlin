@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.core.I128
import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.marker.PhantomPinned
import io.github.kotlinmania.rustlang.core.mem.AddressableArrayLocal
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.RustMutableReference
import kotlin.jvm.JvmName

/**
 * [PhantomPinned] is zero-sized, so zeroizing it simply issues a compiler fence.
 */
public fun PhantomPinned.zeroize() {
    atomicFence()
}

/**
 * [Unit] is zero-sized, so zeroizing it simply issues a compiler fence.
 */
public fun Unit.zeroize() {
    atomicFence()
}

/** Zeroize a mutable [Boolean] reference via volatile write and compiler fence. */
@JvmName("zeroizeBooleanRef")
public fun RustMutableReference<Boolean>.zeroize() {
    volatileWrite(this, false)
    atomicFence()
}

/** Zeroize a mutable [Char] reference via volatile write and compiler fence. */
@JvmName("zeroizeCharRef")
public fun RustMutableReference<Char>.zeroize() {
    volatileWrite(this, '\u0000')
    atomicFence()
}

/** Zeroize a mutable [Float] reference via volatile write and compiler fence. */
@JvmName("zeroizeFloatRef")
public fun RustMutableReference<Float>.zeroize() {
    volatileWrite(this, 0.0f)
    atomicFence()
}

/** Zeroize a mutable [Double] reference via volatile write and compiler fence. */
@JvmName("zeroizeDoubleRef")
public fun RustMutableReference<Double>.zeroize() {
    volatileWrite(this, 0.0)
    atomicFence()
}

/** Zeroize a mutable [Byte] reference via volatile write and compiler fence. */
@JvmName("zeroizeByteRef")
public fun RustMutableReference<Byte>.zeroize() {
    volatileWrite(this, 0.toByte())
    atomicFence()
}

/** Zeroize a mutable [Short] reference via volatile write and compiler fence. */
@JvmName("zeroizeShortRef")
public fun RustMutableReference<Short>.zeroize() {
    volatileWrite(this, 0.toShort())
    atomicFence()
}

/** Zeroize a mutable [Int] reference via volatile write and compiler fence. */
@JvmName("zeroizeIntRef")
public fun RustMutableReference<Int>.zeroize() {
    volatileWrite(this, 0)
    atomicFence()
}

/** Zeroize a mutable [Long] reference via volatile write and compiler fence. */
@JvmName("zeroizeLongRef")
public fun RustMutableReference<Long>.zeroize() {
    volatileWrite(this, 0L)
    atomicFence()
}

/** Zeroize a mutable [I128] reference via volatile write and compiler fence. */
@JvmName("zeroizeI128Ref")
public fun RustMutableReference<I128>.zeroize() {
    volatileWrite(this, I128.ZERO)
    atomicFence()
}

/** Zeroize a mutable [UByte] reference via volatile write and compiler fence. */
@JvmName("zeroizeUByteRef")
public fun RustMutableReference<UByte>.zeroize() {
    volatileWrite(this, 0u.toUByte())
    atomicFence()
}

/** Zeroize a mutable [UShort] reference via volatile write and compiler fence. */
@JvmName("zeroizeUShortRef")
public fun RustMutableReference<UShort>.zeroize() {
    volatileWrite(this, 0u.toUShort())
    atomicFence()
}

/** Zeroize a mutable [UInt] reference via volatile write and compiler fence. */
@JvmName("zeroizeUIntRef")
public fun RustMutableReference<UInt>.zeroize() {
    volatileWrite(this, 0u)
    atomicFence()
}

/** Zeroize a mutable [ULong] reference via volatile write and compiler fence. */
@JvmName("zeroizeULongRef")
public fun RustMutableReference<ULong>.zeroize() {
    volatileWrite(this, 0uL)
    atomicFence()
}

/** Zeroize a mutable [U128] reference via volatile write and compiler fence. */
@JvmName("zeroizeU128Ref")
public fun RustMutableReference<U128>.zeroize() {
    volatileWrite(this, U128.ZERO)
    atomicFence()
}

/** Zeroize every element in this [ByteArray] using volatile memory fill and a compiler fence. */
public fun ByteArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    if (isNotEmpty()) {
        val local = AddressableArrayLocal.fromByteArray(this)
        volatileSet(local.asMutPtr(), 0.toByte(), size, PrimitiveLayouts.I8)
    }
    fill(0)
    atomicFence()
}

/** Zeroize every element in this [ShortArray] using volatile memory fill and a compiler fence. */
public fun ShortArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    if (isNotEmpty()) {
        val local = AddressableArrayLocal.fromShortArray(this)
        volatileSet(local.asMutPtr(), 0.toShort(), size, PrimitiveLayouts.I16)
    }
    fill(0)
    atomicFence()
}

/** Zeroize every element in this [IntArray] using volatile memory fill and a compiler fence. */
public fun IntArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    if (isNotEmpty()) {
        val local = AddressableArrayLocal.fromIntArray(this)
        volatileSet(local.asMutPtr(), 0, size, PrimitiveLayouts.I32)
    }
    fill(0)
    atomicFence()
}

/** Zeroize every element in this [LongArray] using volatile memory fill and a compiler fence. */
public fun LongArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    if (isNotEmpty()) {
        val local = AddressableArrayLocal.fromLongArray(this)
        volatileSet(local.asMutPtr(), 0L, size, PrimitiveLayouts.I64)
    }
    fill(0L)
    atomicFence()
}

/** Zeroize every element in this [UByteArray] using volatile memory fill and a compiler fence. */
public fun UByteArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    if (isNotEmpty()) {
        val local = AddressableArrayLocal.fromUByteArray(this)
        volatileSet(local.asMutPtr(), 0u.toUByte(), size, PrimitiveLayouts.U8)
    }
    fill(0u)
    atomicFence()
}

/** Zeroize every element in this [UShortArray] using volatile memory fill and a compiler fence. */
public fun UShortArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    if (isNotEmpty()) {
        val local = AddressableArrayLocal.fromUShortArray(this)
        volatileSet(local.asMutPtr(), 0u.toUShort(), size, PrimitiveLayouts.U16)
    }
    fill(0u)
    atomicFence()
}

/** Zeroize every element in this [UIntArray] using volatile memory fill and a compiler fence. */
public fun UIntArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    if (isNotEmpty()) {
        val local = AddressableArrayLocal.fromUIntArray(this)
        volatileSet(local.asMutPtr(), 0u, size, PrimitiveLayouts.U32)
    }
    fill(0u)
    atomicFence()
}

/** Zeroize every element in this [ULongArray] using volatile memory fill and a compiler fence. */
public fun ULongArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    if (isNotEmpty()) {
        val local = AddressableArrayLocal.fromULongArray(this)
        volatileSet(local.asMutPtr(), 0uL, size, PrimitiveLayouts.U64)
    }
    fill(0uL)
    atomicFence()
}

/** Zeroize every element in this [BooleanArray] using volatile memory fill and a compiler fence. */
public fun BooleanArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    if (isNotEmpty()) {
        val local = AddressableArrayLocal.fromBooleanArray(this)
        volatileSet(local.asMutPtr(), false, size, PrimitiveLayouts.BOOL)
    }
    fill(false)
    atomicFence()
}

/** Zeroize every element in this [CharArray] and issue a compiler fence. */
public fun CharArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    fill('\u0000')
    atomicFence()
}

/** Zeroize every element in this [FloatArray] using volatile memory fill and a compiler fence. */
public fun FloatArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    if (isNotEmpty()) {
        val local = AddressableArrayLocal.fromFloatArray(this)
        volatileSet(local.asMutPtr(), 0.0f, size, PrimitiveLayouts.F32)
    }
    fill(0.0f)
    atomicFence()
}

/** Zeroize every element in this [DoubleArray] using volatile memory fill and a compiler fence. */
public fun DoubleArray.zeroize() {
    check(size <= Int.MAX_VALUE)
    if (isNotEmpty()) {
        val local = AddressableArrayLocal.fromDoubleArray(this)
        volatileSet(local.asMutPtr(), 0.0, size, PrimitiveLayouts.F64)
    }
    fill(0.0)
    atomicFence()
}

/** Zeroize every [Zeroize] element in this array and issue a compiler fence. */
public fun <Z : Zeroize> Array<Z>.zeroize() {
    iterator().zeroize()
}

/** Zeroize every [Zeroize] element visited by this iterator. */
public fun <Z : Zeroize> Iterator<Z>.zeroize() {
    for (elem in this) {
        elem.zeroize()
    }
    atomicFence()
}
