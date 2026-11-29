// port-lint: tests tests/zeroize_derive.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.boxed.Box
import io.github.kotlinmania.rustlang.alloc.boxed.new
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.ops.deref.DerefMut
import io.github.kotlinmania.rustlang.core.ops.drop.Drop
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class ZeroizeNoDropStruct(
    val value: UByteArray,
) : Zeroize,
    Drop {
    override fun zeroize() {
        value.zeroize()
    }

    override fun drop() {
        // Explicit custom Drop coexisting with Zeroize without conflicting derived Drop.
    }
}

private sealed class ZeroizeNoDropEnum :
    Zeroize,
    Drop {
    class Variant(
        val value: UByteArray,
    ) : ZeroizeNoDropEnum()

    override fun zeroize() {
        when (this) {
            is Variant -> value.zeroize()
        }
    }

    override fun drop() {
        // Explicit custom Drop coexisting with Zeroize without conflicting derived Drop.
    }
}

private sealed class DeriveEnumTestZ :
    Zeroize,
    ZeroizeOnDrop,
    Drop {
    data object Variant1 : DeriveEnumTestZ()

    class Variant2(
        var field0: Int,
    ) : DeriveEnumTestZ()

    override fun zeroize() {
        when (this) {
            Variant1 -> atomicFence()
            is Variant2 -> {
                field0 = 0
                atomicFence()
            }
        }
    }

    override fun drop() {
        zeroize()
    }
}

private sealed class DeriveEnumDropZ :
    Zeroize,
    ZeroizeOnDrop,
    Drop {
    data object Variant1 : DeriveEnumDropZ()

    class Variant2(
        var field0: Int,
    ) : DeriveEnumDropZ()

    override fun zeroize() {
        if (this is Variant2) {
            field0 = 0
        }
        atomicFence()
    }

    override fun drop() {
        zeroize()
    }
}

private sealed class DeriveEnumOnlyDropZ :
    ZeroizeOnDrop,
    Drop {
    data object Variant1 : DeriveEnumOnlyDropZ()

    class Variant2(
        var field0: Int,
    ) : DeriveEnumOnlyDropZ()

    override fun drop() {
        if (this is Variant2) {
            field0 = 0
        }
        atomicFence()
    }
}

private sealed class DeriveEnumSkipZ :
    Zeroize,
    ZeroizeOnDrop,
    Drop {
    data object Variant1 : DeriveEnumSkipZ()

    class Variant2(
        val field0: UByteArray,
    ) : DeriveEnumSkipZ()

    class Variant3(
        val string: RustAllocString,
        val vec: Vec<UByte, Global>,
        val bytearray: UByteArray,
        var number: Int,
        var boolean: Boolean,
    ) : DeriveEnumSkipZ()

    class Variant4(
        val string: RustAllocString,
        val vec: Vec<UByte, Global>,
        val bytearray: UByteArray,
        var number: Int,
        var boolean: Boolean,
    ) : DeriveEnumSkipZ()

    override fun zeroize() {
        when (this) {
            Variant1 -> atomicFence()
            is Variant2 -> atomicFence()
            is Variant3 -> atomicFence()
            is Variant4 -> {
                string.zeroize()
                vec.zeroize()
                number = 0
                boolean = false
            }
        }
    }

    override fun drop() {
        zeroize()
    }
}

class ZeroizeDeriveTest {
    @Test
    fun deriveTupleStructTest() {
        class Z(
            val field0: UByteArray,
        ) : Zeroize,
            ZeroizeOnDrop,
            Drop {
            override fun zeroize() {
                field0.zeroize()
            }

            override fun drop() {
                zeroize()
            }
        }

        val value = Z(ubyteArrayOf(1u, 2u, 3u))
        value.zeroize()
        assertContentEquals(ubyteArrayOf(0u, 0u, 0u), value.field0)
    }

    @Test
    fun deriveStructTest() {
        class Z(
            val string: RustAllocString,
            val vec: Vec<UByte, Global>,
            val bytearray: UByteArray,
            var number: Int,
            var boolean: Boolean,
        ) : Zeroize,
            ZeroizeOnDrop,
            Drop {
            override fun zeroize() {
                string.zeroize()
                vec.zeroize()
                bytearray.zeroize()
                number = 0
                boolean = false
            }

            override fun drop() {
                zeroize()
            }
        }

        val strVal = RustAllocString.from("Hello, world!")
        val vecVal = Vec.fromList(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte()), PrimitiveLayouts.U8)
        strVal.use { s ->
            vecVal.use { v ->
                val value =
                    Z(
                        string = s,
                        vec = v,
                        bytearray = ubyteArrayOf(4u, 5u, 6u),
                        number = 42,
                        boolean = true,
                    )
                value.zeroize()
                assertTrue(value.string.isEmpty())
                assertTrue(value.vec.isEmpty())
                assertContentEquals(ubyteArrayOf(0u, 0u, 0u), value.bytearray)
                assertEquals(0, value.number)
                assertFalse(value.boolean)
            }
        }
    }

    @Test
    fun deriveEnumTest() {
        val value: DeriveEnumTestZ = DeriveEnumTestZ.Variant2(26)
        value.zeroize()
        assertTrue(value is DeriveEnumTestZ.Variant2 && value.field0 == 0)
        assertEquals(DeriveEnumTestZ.Variant1, DeriveEnumTestZ.Variant1)
    }

    @Test
    fun deriveStructDrop() {
        class Z(
            val field0: UByteArray,
        ) : Zeroize,
            ZeroizeOnDrop,
            Drop {
            override fun zeroize() {
                field0.zeroize()
            }

            override fun drop() {
                zeroize()
            }
        }

        val z = Z(ubyteArrayOf(9u, 8u, 7u))
        val zAny: Any = z
        assertTrue(zAny is Drop)
        z.drop()
        assertContentEquals(ubyteArrayOf(0u, 0u, 0u), z.field0)
    }

    @Test
    fun deriveEnumDrop() {
        val z: DeriveEnumDropZ = DeriveEnumDropZ.Variant2(19)
        val zAny: Any = z
        assertTrue(zAny is Drop)
        z.drop()
        assertTrue(z is DeriveEnumDropZ.Variant2 && z.field0 == 0)
        assertEquals(DeriveEnumDropZ.Variant1, DeriveEnumDropZ.Variant1)
    }

    @Test
    fun deriveStructOnlyDrop() {
        class Z(
            val field0: UByteArray,
        ) : ZeroizeOnDrop,
            Drop {
            override fun drop() {
                field0.zeroize()
            }
        }

        val z = Z(ubyteArrayOf(1u, 2u, 3u))
        val zAny: Any = z
        assertTrue(zAny is Drop)
        z.drop()
        assertContentEquals(ubyteArrayOf(0u, 0u, 0u), z.field0)
    }

    @Test
    fun deriveEnumOnlyDrop() {
        val z: DeriveEnumOnlyDropZ = DeriveEnumOnlyDropZ.Variant2(77)
        val zAny: Any = z
        assertTrue(zAny is Drop)
        z.drop()
        assertTrue(z is DeriveEnumOnlyDropZ.Variant2 && z.field0 == 0)
        assertEquals(DeriveEnumOnlyDropZ.Variant1, DeriveEnumOnlyDropZ.Variant1)
    }

    @Test
    fun zeroizeNoDropCoexistsWithCustomDrop() {
        val s = ZeroizeNoDropStruct(ubyteArrayOf(1u, 2u, 3u))
        s.drop()
        assertContentEquals(ubyteArrayOf(1u, 2u, 3u), s.value)
        s.zeroize()
        assertContentEquals(ubyteArrayOf(0u, 0u, 0u), s.value)

        val e = ZeroizeNoDropEnum.Variant(ubyteArrayOf(4u, 5u, 6u))
        e.drop()
        assertContentEquals(ubyteArrayOf(4u, 5u, 6u), e.value)
        e.zeroize()
        assertContentEquals(ubyteArrayOf(0u, 0u, 0u), e.value)
    }

    @Test
    fun deriveStructSkip() {
        class Z(
            val string: RustAllocString,
            val vec: Vec<UByte, Global>,
            val bytearray: UByteArray,
            var number: Int,
            var boolean: Boolean,
        ) : Zeroize,
            ZeroizeOnDrop,
            Drop {
            override fun zeroize() {
                string.zeroize()
                vec.zeroize()
                number = 0
                boolean = false
            }

            override fun drop() {
                zeroize()
            }
        }

        val strVal = RustAllocString.from("Hello, world!")
        val vecVal = Vec.fromList(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte()), PrimitiveLayouts.U8)
        strVal.use { s ->
            vecVal.use { v ->
                val value =
                    Z(
                        string = s,
                        vec = v,
                        bytearray = ubyteArrayOf(4u, 5u, 6u),
                        number = 42,
                        boolean = true,
                    )
                value.zeroize()
                assertTrue(value.string.isEmpty())
                assertTrue(value.vec.isEmpty())
                assertContentEquals(ubyteArrayOf(4u, 5u, 6u), value.bytearray)
                assertEquals(0, value.number)
                assertFalse(value.boolean)
            }
        }
    }

    @Test
    fun deriveEnumSkip() {
        assertEquals(DeriveEnumSkipZ.Variant1, DeriveEnumSkipZ.Variant1)
        val value2: DeriveEnumSkipZ = DeriveEnumSkipZ.Variant2(ubyteArrayOf(4u, 5u, 6u))
        value2.zeroize()
        assertTrue(value2 is DeriveEnumSkipZ.Variant2 && value2.field0.contentEquals(ubyteArrayOf(4u, 5u, 6u)))

        val str3 = RustAllocString.from("Hello, world!")
        val vec3 = Vec.fromList(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte()), PrimitiveLayouts.U8)
        str3.use { s3 ->
            vec3.use { v3 ->
                val value3: DeriveEnumSkipZ =
                    DeriveEnumSkipZ.Variant3(
                        string = s3,
                        vec = v3,
                        bytearray = ubyteArrayOf(4u, 5u, 6u),
                        number = 42,
                        boolean = true,
                    )
                value3.zeroize()
                assertTrue(
                    value3 is DeriveEnumSkipZ.Variant3 &&
                        value3.string.asStr() == "Hello, world!" &&
                        value3.vec.asSlice() == listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte()) &&
                        value3.bytearray.contentEquals(ubyteArrayOf(4u, 5u, 6u)) &&
                        value3.number == 42 &&
                        value3.boolean,
                )
            }
        }

        val str4 = RustAllocString.from("Hello, world!")
        val vec4 = Vec.fromList(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte()), PrimitiveLayouts.U8)
        str4.use { s4 ->
            vec4.use { v4 ->
                val value4: DeriveEnumSkipZ =
                    DeriveEnumSkipZ.Variant4(
                        string = s4,
                        vec = v4,
                        bytearray = ubyteArrayOf(4u, 5u, 6u),
                        number = 42,
                        boolean = true,
                    )
                value4.zeroize()
                assertTrue(
                    value4 is DeriveEnumSkipZ.Variant4 &&
                        value4.string.isEmpty() &&
                        value4.vec.isEmpty() &&
                        value4.bytearray.contentEquals(ubyteArrayOf(4u, 5u, 6u)) &&
                        value4.number == 0 &&
                        !value4.boolean,
                )
            }
        }
    }

    @Test
    fun deriveBound() {
        class U8Token(
            var raw: UByte,
        ) : Zeroize {
            override fun zeroize() {
                raw = 0u
                atomicFence()
            }
        }

        class Z<X : Zeroize>(
            val field0: X,
        ) : Zeroize {
            override fun zeroize() {
                field0.zeroize()
            }
        }

        val value = Z(U8Token(5u))
        value.zeroize()
        assertEquals(0u.toUByte(), value.field0.raw)
    }

    @Test
    fun deriveInheritZeroizeOnDrop() {
        class X(
            val field0: UByteArray,
        ) : ZeroizeOnDrop,
            Drop {
            override fun drop() {
                field0.zeroize()
            }
        }

        class Z(
            val field0: X,
        ) : ZeroizeOnDrop,
            Drop {
            override fun drop() {
                field0.zeroizeOrOnDrop()
                field0.drop()
            }
        }

        val value = Z(X(ubyteArrayOf(1u, 2u, 3u)))
        value.drop()
        assertContentEquals(ubyteArrayOf(0u, 0u, 0u), value.field0.field0)
    }

    @Test
    fun deriveInheritFromBoth() {
        class X(
            val field0: UByteArray,
        ) : Zeroize,
            ZeroizeOnDrop,
            Drop {
            override fun zeroize() {
                field0.zeroize()
            }

            override fun drop() {
                zeroize()
            }
        }

        class Z(
            val field0: X,
        ) : ZeroizeOnDrop,
            Drop {
            override fun drop() {
                (field0 as ZeroizeOnDrop).zeroizeOrOnDrop()
                field0.drop()
            }
        }

        val value = Z(X(ubyteArrayOf(1u, 2u, 3u)))
        value.drop()
        assertContentEquals(ubyteArrayOf(0u, 0u, 0u), value.field0.field0)
    }

    @Test
    fun deriveInheritBoth() {
        class X(
            val field0: UByteArray,
        ) : Zeroize,
            ZeroizeOnDrop,
            Drop {
            override fun zeroize() {
                field0.zeroize()
            }

            override fun drop() {
                zeroize()
            }
        }

        class Z(
            val field0: X,
        ) : Zeroize,
            ZeroizeOnDrop,
            Drop {
            override fun zeroize() {
                field0.zeroize()
            }

            override fun drop() {
                (field0 as ZeroizeOnDrop).zeroizeOrOnDrop()
                field0.drop()
            }
        }

        val value = Z(X(ubyteArrayOf(1u, 2u, 3u)))
        value.drop()
        assertContentEquals(ubyteArrayOf(0u, 0u, 0u), value.field0.field0)
    }

    @Test
    fun deriveDeref() {
        class X(
            val field0: UByteArray,
        ) : DerefMut<UByteArray> {
            override fun deref(): UByteArray = field0

            override fun derefMut(): UByteArray = field0
        }

        class Z(
            val field0: X,
        ) : Zeroize,
            ZeroizeOnDrop,
            Drop {
            override fun zeroize() {
                field0.derefMut().zeroize()
            }

            override fun drop() {
                zeroize()
            }
        }

        val value = Z(X(ubyteArrayOf(1u, 2u, 3u)))
        value.drop()
        assertContentEquals(ubyteArrayOf(0u, 0u, 0u), value.field0.field0)
    }

    @Test
    fun deriveZeroizeOnDropGeneric() {
        class CounterCell(
            var v: Int,
        ) : Zeroize {
            override fun zeroize() {
                v = 0
            }
        }

        class Y<T : Zeroize>(
            val field0: Box<T, Global>,
        ) : ZeroizeOnDrop,
            Drop {
            override fun drop() {
                field0.zeroize()
                field0.drop()
            }
        }

        class Z<T : Zeroize>(
            val field0: Vec<T, Global>,
        ) : ZeroizeOnDrop,
            Drop {
            override fun drop() {
                field0.zeroize()
                field0.drop()
            }
        }

        val counterLayout =
            object : TypeLayout<CounterCell> {
                override val alignBytes: Long = 1L
                override val sizeBytes: Long = 0L

                override fun readNative(addr: Long): CounterCell = CounterCell(0)

                override fun writeNative(
                    addr: Long,
                    value: CounterCell,
                ) = Unit

                override fun readBytes(
                    buf: ByteArray,
                    offset: Int,
                ): CounterCell = CounterCell(0)

                override fun writeBytes(
                    buf: ByteArray,
                    offset: Int,
                    value: CounterCell,
                ) = Unit
            }

        val cell = CounterCell(99)
        val y = Y(Box.new(cell, counterLayout))
        y.drop()
        assertEquals(0, cell.v)

        val elem = CounterCell(77)
        val z = Z(Vec.fromList(listOf(elem), counterLayout))
        z.drop()
        assertEquals(0, elem.v)
    }

    @Test
    fun deriveZeroizeUnusedParam() {
        class Z<T>(
            val arr: UIntArray,
            val skipped: T,
        ) : Zeroize {
            override fun zeroize() {
                arr.zeroize()
            }
        }

        val value = Z(UIntArray(5) { 42u }, "retained")
        value.zeroize()
        assertContentEquals(UIntArray(5) { 0u }, value.arr)
        assertEquals("retained", value.skipped)
    }

    @Test
    fun deriveZeroizeWithMarker() {
        // Issue #878: unconstrained skipped field with separate trait marker bound.
        val markerValue = object {}
        class TestHolder<A>(
            val field: A?,
        ) : ZeroizeOnDrop,
            Zeroize {
            override fun zeroize() {
                atomicFence()
            }
        }

        val holder = TestHolder(markerValue)
        holder.zeroize()
        assertNotNull(holder.field)
        val emptyHolder = TestHolder<Any>(null)
        emptyHolder.zeroize()
        assertNull(emptyHolder.field)
    }

    @Test
    fun deriveZeroizeUsedParam() {
        // Issue #878: used generic field bound to Zeroize.
        class Cell(
            var x: Int,
        ) : Zeroize {
            override fun zeroize() {
                x = 0
            }
        }

        class Z<T : Zeroize>(
            val used: T,
        ) : Zeroize {
            override fun zeroize() {
                used.zeroize()
            }
        }

        val value = Z(Cell(12))
        value.zeroize()
        assertEquals(0, value.used.x)
    }
}
