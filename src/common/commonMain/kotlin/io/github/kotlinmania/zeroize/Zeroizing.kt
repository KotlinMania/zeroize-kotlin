@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.alloc.boxed.Box
import io.github.kotlinmania.rustlang.alloc.ffi.cstr.CString
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.I128
import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.alloc.Allocator
import io.github.kotlinmania.rustlang.core.clone.Clone
import io.github.kotlinmania.rustlang.core.convert.AsMut
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.marker.PhantomPinned
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.alignUpBytes
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.ops.deref.DerefMut
import io.github.kotlinmania.rustlang.core.ops.drop.Drop
import io.github.kotlinmania.rustlang.core.ptr.mutptr.cast
import io.github.kotlinmania.serde.SerdeError
import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserialize
import io.github.kotlinmania.serdecore.de.Deserializer
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.Serializer

private fun primitiveElemBytes(sample: Any?): Int =
    when (sample) {
        is Byte, is UByte, is Boolean -> 1
        is Short, is UShort, is Char -> 2
        is Int, is UInt, is Float -> 4
        is Long, is ULong, is Double -> 8
        is I128, is U128 -> 16
        else -> 0
    }

private fun <T, A : Allocator> zeroizeAnyBox(box: Box<T, A>) {
    val inner = box.asMut()
    zeroizeDynamicValue(inner)
    val carrier = Box.cloneFromRefIn(inner, Box.allocator(box))
    box.cloneFrom(carrier)
    atomicFence()
}

internal fun zeroizeDynamicValue(target: Any?) {
    when (target) {
        null -> atomicFence()
        is Zeroize -> target.zeroize()
        is ByteArray -> target.zeroize()
        is ShortArray -> target.zeroize()
        is IntArray -> target.zeroize()
        is LongArray -> target.zeroize()
        is FloatArray -> target.zeroize()
        is DoubleArray -> target.zeroize()
        is BooleanArray -> target.zeroize()
        is CharArray -> target.zeroize()
        is UByteArray -> target.zeroize()
        is UShortArray -> target.zeroize()
        is UIntArray -> target.zeroize()
        is ULongArray -> target.zeroize()
        is RustAllocString -> target.zeroize()
        is StringBuilder -> target.zeroize()
        is CString -> target.zeroize()
        is PhantomPinned -> target.zeroize()
        is PhantomData<*> -> target.zeroize()
        is MaybeUninit<*> -> target.zeroize()
        is Wrapping<*> -> zeroizeDynamicValue(target.value)
        is Box<*, *> -> zeroizeAnyBox(target)
        is Vec<*, *> -> {
            val count = target.len()
            val elemBytes = if (count > 0) primitiveElemBytes(target.get(0)) else 0
            for (i in 0 until count) {
                zeroizeDynamicValue(target.get(i))
            }
            target.clear()
            if (elemBytes > 0) {
                val cap = target.capacity()
                val ptr = target.asMutPtr()
                if (ptr.rawAddress != 0L && cap > 0 && cap < Int.MAX_VALUE) {
                    val totalBytes = cap.toLong() * elemBytes.toLong()
                    check(totalBytes <= Int.MAX_VALUE.toLong())
                    volatileSet(ptr.cast(), 0u.toUByte(), totalBytes.toInt(), PrimitiveLayouts.U8)
                }
            }
            atomicFence()
        }
        is Pair<*, *> -> {
            zeroizeDynamicValue(target.first)
            zeroizeDynamicValue(target.second)
        }
        is Triple<*, *, *> -> {
            zeroizeDynamicValue(target.first)
            zeroizeDynamicValue(target.second)
            zeroizeDynamicValue(target.third)
        }
        is MutableList<*> -> {
            for (elem in target) {
                zeroizeDynamicValue(elem)
            }
            target.clear()
            atomicFence()
        }
        is Array<*> -> {
            for (elem in target) {
                zeroizeDynamicValue(elem)
            }
            atomicFence()
        }
        else -> atomicFence()
    }
}

/**
 * [Zeroizing] is a wrapper for any zeroizable value [Z] which implements a
 * [Drop] / [AutoCloseable] handler that zeroizes dropped values.
 */
public open class Zeroizing<Z>(
    /**
     * Inner value managed by this [Zeroizing] wrapper and zeroized on [drop] / [close].
     */
    public var value: Z,
) : Zeroize,
    ZeroizeOnDrop,
    Drop,
    DerefMut<Z>,
    AsRef<Z>,
    AsMut<Z>,
    Clone<Zeroizing<Z>>,
    Serialize {
    /** Tuple-struct positional accessor matching the inner wrapped value. */
    public var field0: Z
        get() = value
        set(v) {
            value = v
        }

    public companion object {
        /**
         * Move [value] inside a [Zeroizing] wrapper which ensures it will be
         * zeroized when dropped or closed.
         */
        public fun <Z> new(value: Z): Zeroizing<Z> = Zeroizing(value)

        /**
         * Convert [value] into a [Zeroizing] wrapper.
         */
        public fun <Z> from(value: Z): Zeroizing<Z> = Zeroizing(value)

        /**
         * Create a [Zeroizing] wrapper initialized from [defaultValue].
         */
        public fun <Z> default(defaultValue: () -> Z): Zeroizing<Z> = Zeroizing(defaultValue())

        /**
         * Construct a [TypeLayout] for `Zeroizing<Z>` backed by [typeLayoutZ].
         */
        public fun <Z> typeLayout(typeLayoutZ: TypeLayout<Z>): TypeLayout<Zeroizing<Z>> =
            object : TypeLayout<Zeroizing<Z>> {
                override val alignBytes: Long = maxOf(1L, typeLayoutZ.alignBytes)
                override val sizeBytes: Long = alignUpBytes(typeLayoutZ.sizeBytes, alignBytes)

                override fun readNative(addr: Long): Zeroizing<Z> =
                    Zeroizing(typeLayoutZ.readNative(addr))

                override fun writeNative(
                    addr: Long,
                    value: Zeroizing<Z>,
                ) {
                    typeLayoutZ.writeNative(addr, value.value)
                }

                override fun readBytes(
                    buf: ByteArray,
                    offset: Int,
                ): Zeroizing<Z> = Zeroizing(typeLayoutZ.readBytes(buf, offset))

                override fun writeBytes(
                    buf: ByteArray,
                    offset: Int,
                    value: Zeroizing<Z>,
                ) {
                    typeLayoutZ.writeBytes(buf, offset, value.value)
                }
            }

        /**
         * Construct a Serde [Deserialize] implementation for [Zeroizing] of [inner].
         */
        public fun <Z> deserialize(inner: Deserialize<Z>): Deserialize<Zeroizing<Z>> =
            ZeroizingDeserialize(inner)
    }

    override fun deref(): Z = value

    override fun derefMut(): Z = value

    override fun asRef(): Z = value

    override fun asMut(): Z = value

    override fun clone(): Zeroizing<Z> = Zeroizing(value)

    override fun cloneFrom(source: Zeroizing<Z>) {
        zeroize()
        value = source.value
    }

    override fun zeroize() {
        zeroizeDynamicValue(value)
    }

    override fun drop() {
        zeroize()
    }

    override fun close() {
        drop()
    }

    /**
     * Format this wrapper using Rust's `DebugTuple` formatting convention.
     */
    public open fun fmtDebug(out: StringBuilder) {
        DebugTuple(out, "Zeroizing").field(value).finish()
    }

    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> {
        val v = value
        return if (v is Serialize) {
            v.serialize(serializer)
        } else {
            SerdeResult.failure(SerdeError.custom("inner value does not implement Serialize"))
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Zeroizing<*>) return false
        return value == other.value
    }

    override fun hashCode(): Int = value?.hashCode() ?: 0

    override fun toString(): String {
        val sb = StringBuilder()
        fmtDebug(sb)
        return sb.toString()
    }
}

/**
 * Deep-clone a [Zeroizing] wrapper whose inner type implements [Clone].
 */
public fun <Z : Clone<Z>> Zeroizing<Z>.cloneDeep(): Zeroizing<Z> = Zeroizing(value.clone())

/**
 * Delegate `AsRef<T>` through the wrapped value [Zeroizing.value].
 */
public fun <T, Z : AsRef<T>> Zeroizing<Z>.asTargetRef(): T = value.asRef()

/**
 * Delegate `AsMut<T>` through the wrapped value [Zeroizing.value].
 */
public fun <T, Z : AsMut<T>> Zeroizing<Z>.asTargetMut(): T = value.asMut()

/**
 * Borrow the inner slice of a `Zeroizing<Vec<T, A>>` as a read-only [List].
 */
public fun <T, A : Allocator> Zeroizing<Vec<T, A>>.asSliceRef(): List<T> =
    value.asSlice()

/**
 * Serde [Deserialize] implementation for [Zeroizing] wrappers.
 */
public class ZeroizingDeserialize<Z>(
    private val inner: Deserialize<Z>,
) : Deserialize<Zeroizing<Z>> {
    override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<Zeroizing<Z>> =
        inner.deserialize(deserializer).map { Zeroizing(it) }

    override fun <D : Deserializer> deserializeInPlace(
        deserializer: D,
        place: (Zeroizing<Z>) -> Unit,
    ): SerdeResult<Unit> =
        inner.deserialize(deserializer).map { place(Zeroizing(it)) }
}

/**
 * Extension helper to create a [ZeroizingDeserialize] from an existing [Deserialize].
 */
public fun <Z> Deserialize<Z>.zeroizing(): Deserialize<Zeroizing<Z>> = ZeroizingDeserialize(this)
