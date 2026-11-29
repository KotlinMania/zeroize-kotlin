// port-lint: tests tests/zeroize.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.alloc.boxed.Box
import io.github.kotlinmania.rustlang.alloc.boxed.new
import io.github.kotlinmania.rustlang.alloc.ffi.cstr.CString
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.alloc.vec.new
import io.github.kotlinmania.rustlang.core.I128
import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.marker.PhantomPinned
import io.github.kotlinmania.rustlang.core.mem.AddressableLocal
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.RustMutableReference
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.mem.sizeOf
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
import io.github.kotlinmania.rustlang.core.ops.drop.Drop
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private class ZeroizedOnDrop(
    var value: ULong,
) : Zeroize,
    Drop {
    override fun zeroize() {
        val local = AddressableLocal(value, PrimitiveLayouts.U64)
        RustMutableReference(local.asMutPtr(), PrimitiveLayouts.U64).zeroize()
        value = local.getValue(null, ::value)
    }

    override fun drop() {
        zeroize()
    }

    override fun equals(other: Any?): Boolean =
        other is ZeroizedOnDrop && value == other.value

    override fun hashCode(): Int = value.hashCode()
}

private class ScalarByteCell(
    var value: UByte,
) : Zeroize {
    override fun zeroize() {
        val local = AddressableLocal(value, PrimitiveLayouts.U8)
        RustMutableReference(local.asMutPtr(), PrimitiveLayouts.U8).zeroize()
        value = local.getValue(null, ::value)
    }

    override fun equals(other: Any?): Boolean =
        other is ScalarByteCell && value == other.value

    override fun hashCode(): Int = value.hashCode()
}

class ZeroizeTest {
    @Test
    fun nonZero() {
        val i8 = NonZero.fromMut<NonZeroI8Inner, Byte>(42)!!
        i8.zeroize()
        assertEquals(1.toByte(), i8.read().get())

        val i16 = NonZero.fromMut<NonZeroI16Inner, Short>(42)!!
        i16.zeroize()
        assertEquals(1.toShort(), i16.read().get())

        val i32 = NonZero.fromMut<NonZeroI32Inner, Int>(42)!!
        i32.zeroize()
        assertEquals(1, i32.read().get())

        val i64 = NonZero.fromMut<NonZeroI64Inner, Long>(42L)!!
        i64.zeroize()
        assertEquals(1L, i64.read().get())

        val i128 = NonZero.fromMut<NonZeroI128Inner, I128>(I128.fromLong(42L))!!
        i128.zeroize()
        assertEquals(I128.ONE, i128.read().get())

        val isize = NonZero.fromMut<NonZeroIsizeInner, Int>(42)!!
        isize.zeroize()
        assertEquals(1, isize.read().get())

        val u8 = NonZero.fromMut<NonZeroU8Inner, UByte>(42u)!!
        u8.zeroize()
        assertEquals(1u.toUByte(), u8.read().get())

        val u16 = NonZero.fromMut<NonZeroU16Inner, UShort>(42u)!!
        u16.zeroize()
        assertEquals(1u.toUShort(), u16.read().get())

        val u32 = NonZero.fromMut<NonZeroU32Inner, UInt>(42u)!!
        u32.zeroize()
        assertEquals(1u, u32.read().get())

        val u64 = NonZero.fromMut<NonZeroU64Inner, ULong>(42uL)!!
        u64.zeroize()
        assertEquals(1uL, u64.read().get())

        val u128 = NonZero.fromMut<NonZeroU128Inner, U128>(U128.fromULong(42uL))!!
        u128.zeroize()
        assertEquals(U128.ONE, u128.read().get())

        val usize = NonZero.fromMut<NonZeroUsizeInner, Int>(42)!!
        usize.zeroize()
        assertEquals(1, usize.read().get())
    }

    @Test
    fun zeroizeByteArrays() {
        val arr = UByteArray(137) { 42u.toUByte() }
        arr.zeroize()
        assertContentEquals(UByteArray(137) { 0u.toUByte() }, arr)
    }

    @Test
    fun zeroizeOnDropByteArrays() {
        val arr = arrayOf(ZeroizedOnDrop(42uL))
        for (elem in arr) {
            elem.drop()
        }
        assertEquals(listOf(ZeroizedOnDrop(0uL)), arr.toList())
    }

    @Test
    fun zeroizeMaybeuninitByteArrays() {
        val arr = MutableList(64) { MaybeUninit.new(42uL, PrimitiveLayouts.U64) }
        arr.zeroize(PrimitiveLayouts.U64)
        val arrInit = ULongArray(64) { arr[it].assumeInit() }
        assertContentEquals(ULongArray(64) { 0uL }, arrInit)
    }

    @Test
    fun zeroizeCheckZerosizeTypes() {
        assertEquals(0, sizeOf(PrimitiveLayouts.UNIT))
        assertEquals(0, sizeOf(PhantomPinned.typeLayout()))
        assertEquals(0, sizeOf(PhantomData.typeLayout<Int>()))
    }

    @Test
    fun zeroizeCheckTuple() {
        val tup1 = Tuple1(ScalarByteCell(42u))
        tup1.zeroize()
        assertEquals(ScalarByteCell(0u), tup1.field0)

        val tup2 = Pair(ScalarByteCell(42u), ScalarByteCell(42u))
        tup2.zeroize()
        assertEquals(Pair(ScalarByteCell(0u), ScalarByteCell(0u)), tup2)
    }

    @Test
    fun zeroizeOnDropCheckTuple() {
        val tup1 = Tuple1(ZeroizedOnDrop(42uL))
        tup1.field0.drop()
        assertEquals(ZeroizedOnDrop(0uL), tup1.field0)

        val tup2 = Pair(ZeroizedOnDrop(42uL), ZeroizedOnDrop(42uL))
        tup2.first.drop()
        tup2.second.drop()
        assertEquals(Pair(ZeroizedOnDrop(0uL), ZeroizedOnDrop(0uL)), tup2)
    }

    @Test
    fun zeroizeVec() {
        val vec = Vec.fromElem(42, 3, PrimitiveLayouts.I32)
        vec.use {
            it.zeroize()
            assertTrue(it.isEmpty())
        }
    }

    @Test
    fun zeroizeVecEntireCapacity() {
        class PanicOnNonZeroDrop(
            var value: ULong,
        ) : Zeroize,
            Drop {
            override fun zeroize() {
                value = 0uL
            }

            override fun drop() {
                if (value != 0uL) {
                    error("dropped non-zeroized data")
                }
            }
        }

        val panicLayout =
            object : TypeLayout<PanicOnNonZeroDrop> {
                override val alignBytes: Long = 8L
                override val sizeBytes: Long = 8L

                override fun readNative(addr: Long): PanicOnNonZeroDrop =
                    PanicOnNonZeroDrop(PrimitiveLayouts.U64.readNative(addr))

                override fun writeNative(
                    addr: Long,
                    value: PanicOnNonZeroDrop,
                ) {
                    PrimitiveLayouts.U64.writeNative(addr, value.value)
                }

                override fun readBytes(
                    buf: ByteArray,
                    offset: Int,
                ): PanicOnNonZeroDrop =
                    PanicOnNonZeroDrop(PrimitiveLayouts.U64.readBytes(buf, offset))

                override fun writeBytes(
                    buf: ByteArray,
                    offset: Int,
                    value: PanicOnNonZeroDrop,
                ) {
                    PrimitiveLayouts.U64.writeBytes(buf, offset, value.value)
                }
            }

        val vec = Vec.fromElem(PanicOnNonZeroDrop(42uL), 2, panicLayout)
        vec.use {
            it.setLen(1)
            it.zeroize(panicLayout)
            it.setLen(2)
            for (i in 0 until it.len()) {
                it.get(i).drop()
            }
        }
    }

    @Test
    fun zeroizeString() {
        val string = RustAllocString.from("Hello, world!")
        string.use {
            it.zeroize()
            assertTrue(it.isEmpty())
        }
    }

    @Test
    fun zeroizeStringEntireCapacity() {
        val string = RustAllocString.from("Hello, world!")
        string.use {
            it.truncate(5)
            it.zeroize()

            val asVec = it.intoBytes()
            asVec.use { vec ->
                vec.setLen(vec.capacity())
                assertTrue(vec.asSlice().all { byte -> byte == 0u.toUByte() })
            }
        }
    }

    @Test
    fun zeroizeCString() {
        // Upstream marks post-reallocation origPtr read-after-free as ignored UB; verify the post-zeroize buffer contract cleanly.
        val cstring = CString.new("Hello, world!").unwrap()
        cstring.use {
            it.zeroize()
            assertTrue(it.asBytes().isEmpty())
            assertEquals(listOf(0u.toUByte()), it.asBytesWithNul())
        }
    }

    @Test
    fun zeroizeBox() {
        val boxedArr = Box.new(UByteArray(3) { 42u.toUByte() }, PrimitiveArrayLayouts.uByteArray(3))
        boxedArr.use {
            it.zeroize()
            assertContentEquals(UByteArray(3) { 0u.toUByte() }, it.asRef())
        }
    }

    @Test
    fun asref() {
        val vecBuffer = Zeroizing.default { Vec.new(PrimitiveLayouts.U8) }
        vecBuffer.use {
            val asMut = it.asMut()
            val asRef = it.asRef()
            assertTrue(asMut.isEmpty())
            assertTrue(asRef.isEmpty())
        }

        val boxBuffer = Zeroizing.default { Box.new(UByteArray(0), PrimitiveArrayLayouts.uByteArray(0)) }
        boxBuffer.use {
            val asMut = it.asTargetMut()
            val asRef = it.asTargetRef()
            assertEquals(0, asMut.size)
            assertEquals(0, asRef.size)
        }
    }
}
