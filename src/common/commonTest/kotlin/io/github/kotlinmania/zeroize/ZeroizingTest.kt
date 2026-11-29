@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.zeroize

import io.github.kotlinmania.rustlang.alloc.boxed.Box
import io.github.kotlinmania.rustlang.alloc.boxed.new
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.clone.Clone
import io.github.kotlinmania.rustlang.core.mem.AddressableLocal
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.RustMutableReference
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.serde.SerdeError
import io.github.kotlinmania.serde.SerdeResult
import io.github.kotlinmania.serdecore.de.Deserialize
import io.github.kotlinmania.serdecore.de.Deserializer
import io.github.kotlinmania.serdecore.de.Visitor
import io.github.kotlinmania.serdecore.ser.Serialize
import io.github.kotlinmania.serdecore.ser.SerializeMap
import io.github.kotlinmania.serdecore.ser.SerializeSeq
import io.github.kotlinmania.serdecore.ser.SerializeStruct
import io.github.kotlinmania.serdecore.ser.SerializeStructVariant
import io.github.kotlinmania.serdecore.ser.SerializeTuple
import io.github.kotlinmania.serdecore.ser.SerializeTupleStruct
import io.github.kotlinmania.serdecore.ser.SerializeTupleVariant
import io.github.kotlinmania.serdecore.ser.Serializer
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

private class Counter(
    var zeroizeCalls: Int = 0,
) : Zeroize,
    Clone<Counter> {
    override fun zeroize() {
        zeroizeCalls += 1
    }

    override fun clone(): Counter = Counter(zeroizeCalls)
}

private data class ZeroDefaultFlag(
    val code: Int,
) : DefaultIsZeroes

private class RefCountedSecret(
    var refs: Int,
    val bytes: ByteArray,
) : TryZeroize {
    override fun tryZeroize(): Boolean {
        if (refs > 1) return false
        bytes.zeroize()
        return true
    }
}

private class SerializableSecret(
    var secret: String,
) : Zeroize,
    Serialize {
    override fun zeroize() {
        secret = ""
    }

    override fun <Ok> serialize(serializer: Serializer<Ok>): SerdeResult<Ok> =
        serializer.serializeStr(secret)
}

private object SerializableSecretDeserialize : Deserialize<SerializableSecret> {
    override fun <D : Deserializer> deserialize(deserializer: D): SerdeResult<SerializableSecret> =
        SerdeResult.success(SerializableSecret("deserialized-secret"))
}

class ZeroizingTest {
    @Test
    fun newAndFromExposeValue() {
        val inner = Counter()
        val fromNew = Zeroizing.new(inner)
        val fromConv = Zeroizing.from(inner)
        assertSame(inner, fromNew.value)
        assertSame(inner, fromNew.field0)
        assertSame(inner, fromConv.value)
    }

    @Test
    fun referenceAccessorsExposeValue() {
        val inner = Counter()
        val wrapper = Zeroizing(inner)

        assertSame(inner, wrapper.deref())
        assertSame(inner, wrapper.derefMut())
        assertSame(inner, wrapper.asRef())
        assertSame(inner, wrapper.asMut())
    }

    @Test
    fun zeroizeAndCloseDelegateToInner() {
        val inner = Counter()
        Zeroizing(inner).use {
            assertEquals(0, inner.zeroizeCalls)
        }
        assertEquals(1, inner.zeroizeCalls)

        val rawBytes = byteArrayOf(1, 2, 3, 4)
        Zeroizing(rawBytes).use {
            assertEquals(4, it.value.size)
        }
        assertContentEquals(byteArrayOf(0, 0, 0, 0), rawBytes)
    }

    @Test
    fun cloneDeepAndCloneFrom() {
        val a = Counter(0)
        val b = Counter(5)
        val wrapperA = Zeroizing(a)
        val wrapperB = Zeroizing(b)
        val deepCopy = wrapperB.cloneDeep()
        assertEquals(5, deepCopy.value.zeroizeCalls)
        wrapperA.cloneFrom(wrapperB)
        assertEquals(1, a.zeroizeCalls)
        assertSame(b, wrapperA.value)
    }

    @Test
    fun fmtDebugAndTypeLayoutRoundTrip() {
        val layout = Zeroizing.typeLayout(PrimitiveLayouts.U32)
        assertEquals(4L, layout.sizeBytes)
        assertEquals(4L, layout.alignBytes)

        val buf = ByteArray(4)
        layout.writeBytes(buf, 0, Zeroizing(0x11223344u))
        val decoded = layout.readBytes(buf, 0)
        assertEquals(0x11223344u, decoded.value)
        assertEquals("Zeroizing(${0x11223344u})", decoded.toString())
    }

    @Test
    fun zeroizeNumericAndUnsignedArrays() {
        val shorts = ShortArray(3) { 42 }
        val ints = IntArray(3) { 42 }
        val longs = LongArray(3) { 42L }
        val floats = FloatArray(3) { 42.0f }
        val doubles = DoubleArray(3) { 42.0 }
        val ubytes = UByteArray(3) { 42u }
        val ushorts = UShortArray(3) { 42u }
        val uints = UIntArray(3) { 42u }
        val ulongs = ULongArray(3) { 42uL }
        val chars = charArrayOf('s', 'e', 'c', 'r', 'e', 't')
        val booleans = BooleanArray(3) { true }

        shorts.zeroize()
        ints.zeroize()
        longs.zeroize()
        floats.zeroize()
        doubles.zeroize()
        ubytes.zeroize()
        ushorts.zeroize()
        uints.zeroize()
        ulongs.zeroize()
        chars.zeroize()
        booleans.zeroize()

        assertContentEquals(ShortArray(3), shorts)
        assertContentEquals(IntArray(3), ints)
        assertContentEquals(LongArray(3), longs)
        assertContentEquals(FloatArray(3), floats)
        assertContentEquals(DoubleArray(3), doubles)
        assertContentEquals(UByteArray(3), ubytes)
        assertContentEquals(UShortArray(3), ushorts)
        assertContentEquals(UIntArray(3), uints)
        assertContentEquals(ULongArray(3), ulongs)
        assertContentEquals(CharArray(6), chars)
        assertContentEquals(BooleanArray(3), booleans)
    }

    @Test
    fun defaultIsZeroesTryZeroizeFlatTypeAndNullable() {
        val flags = arrayOf(ZeroDefaultFlag(7), ZeroDefaultFlag(9))
        flags.zeroizeDefaultIsZeroes(ZeroDefaultFlag(0))
        assertEquals(listOf(ZeroDefaultFlag(0), ZeroDefaultFlag(0)), flags.toList())

        val shared = RefCountedSecret(refs = 2, bytes = byteArrayOf(5, 6))
        assertFalse(shared.tryZeroize())
        assertContentEquals(byteArrayOf(5, 6), shared.bytes)
        shared.refs = 1
        assertTrue(shared.tryZeroize())
        assertContentEquals(byteArrayOf(0, 0), shared.bytes)

        val flatLocal = AddressableLocal(0xCAFEBABEuL, PrimitiveLayouts.U64)
        zeroizeFlatType(flatLocal.asMutPtr(), PrimitiveLayouts.U64)
        assertEquals(0uL, PrimitiveLayouts.U64.readNative(flatLocal.rawAddress))

        val wrapped = Wrapping(Counter())
        wrapped.zeroize()
        assertEquals(1, wrapped.value.zeroizeCalls)

        val nullableCounter: Counter? = Counter()
        zeroizeNullable(nullableCounter)
        assertEquals(1, nullableCounter?.zeroizeCalls)

        var holderSlot: Counter? = Counter()
        val refLayout =
            object : TypeLayout<Counter?> {
                override val alignBytes: Long = 1L
                override val sizeBytes: Long = 0L

                override fun readNative(addr: Long): Counter? =
                    if (addr != 0L) holderSlot else null

                override fun writeNative(
                    addr: Long,
                    value: Counter?,
                ) {
                    check(addr != 0L)
                    holderSlot = value
                }

                override fun readBytes(
                    buf: ByteArray,
                    offset: Int,
                ): Counter? =
                    if (offset < buf.size && buf[offset] != 0.toByte()) holderSlot else null

                override fun writeBytes(
                    buf: ByteArray,
                    offset: Int,
                    value: Counter?,
                ) {
                    if (offset < buf.size) {
                        buf[offset] = if (value == null) 0 else 1
                    }
                    holderSlot = value
                }
            }
        val tracked = holderSlot!!
        RustMutableReference(MutPtr(1L), refLayout).zeroize()
        assertEquals(1, tracked.zeroizeCalls)
        assertNull(holderSlot)
    }

    @Test
    fun zeroizingVecAndBoxClearBackingMemory() {
        val vec = Vec.fromList(listOf(9u.toUByte(), 8u.toUByte(), 7u.toUByte()), PrimitiveLayouts.U8)
        vec.use { innerVec ->
            Zeroizing(innerVec).use { wrapped ->
                assertEquals(listOf(9u.toUByte(), 8u.toUByte(), 7u.toUByte()), wrapped.asSliceRef())
            }
            assertTrue(innerVec.isEmpty())
            innerVec.setLen(innerVec.capacity())
            assertTrue(innerVec.asSlice().all { it == 0u.toUByte() })
        }

        val boxed = Box.new(ubyteArrayOf(11u, 22u, 33u), PrimitiveArrayLayouts.uByteArray(3))
        boxed.use { innerBox ->
            Zeroizing(innerBox).use { wrapped ->
                assertContentEquals(ubyteArrayOf(11u, 22u, 33u), wrapped.asTargetRef())
            }
            assertContentEquals(ubyteArrayOf(0u, 0u, 0u), innerBox.asRef())
        }
    }

    @Test
    fun zeroizingSerializeAndDeserialize() {
        val secret = SerializableSecret("sensitive")
        val wrapper = Zeroizing(secret)
        val deserializer = SerializableSecretDeserialize.zeroizing()

        val serializer =
            object : Serializer<String> {
                override fun serializeBool(v: Boolean): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeI8(v: Byte): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeI16(v: Short): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeI32(v: Int): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeI64(v: Long): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeI128(value: String): SerdeResult<String> = SerdeResult.success(value)

                override fun serializeU8(v: UByte): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeU16(v: UShort): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeU32(v: UInt): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeU64(v: ULong): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeU128(value: String): SerdeResult<String> = SerdeResult.success(value)

                override fun serializeF32(v: Float): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeF64(v: Double): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeChar(v: Char): SerdeResult<String> = SerdeResult.success(v.toString())

                override fun serializeStr(v: String): SerdeResult<String> = SerdeResult.success(v)

                override fun serializeBytes(v: ByteArray): SerdeResult<String> = SerdeResult.success(v.decodeToString())

                override fun serializeNone(): SerdeResult<String> = SerdeResult.success("None")

                override fun <T : Serialize> serializeSome(value: T): SerdeResult<String> = value.serialize(this)

                override fun serializeUnit(): SerdeResult<String> = SerdeResult.success("()")

                override fun serializeUnitStruct(name: String): SerdeResult<String> = SerdeResult.success(name)

                override fun serializeUnitVariant(
                    name: String,
                    variantIndex: UInt,
                    variant: String,
                ): SerdeResult<String> = SerdeResult.success("$name::$variant")

                override fun <T : Serialize> serializeNewtypeStruct(
                    name: String,
                    value: T,
                ): SerdeResult<String> = value.serialize(this)

                override fun <T : Serialize> serializeNewtypeVariant(
                    name: String,
                    variantIndex: UInt,
                    variant: String,
                    value: T,
                ): SerdeResult<String> = value.serialize(this)

                override fun serializeSeq(len: Int?): SerdeResult<SerializeSeq<String>> =
                    SerdeResult.failure(SerdeError.custom("unsupported"))

                override fun serializeTuple(len: Int): SerdeResult<SerializeTuple<String>> =
                    SerdeResult.failure(SerdeError.custom("unsupported"))

                override fun serializeTupleStruct(
                    name: String,
                    len: Int,
                ): SerdeResult<SerializeTupleStruct<String>> =
                    SerdeResult.failure(SerdeError.custom("unsupported"))

                override fun serializeTupleVariant(
                    name: String,
                    variantIndex: UInt,
                    variant: String,
                    len: Int,
                ): SerdeResult<SerializeTupleVariant<String>> =
                    SerdeResult.failure(SerdeError.custom("unsupported"))

                override fun serializeMap(len: Int?): SerdeResult<SerializeMap<String>> =
                    SerdeResult.failure(SerdeError.custom("unsupported"))

                override fun serializeStruct(
                    name: String,
                    len: Int,
                ): SerdeResult<SerializeStruct<String>> =
                    SerdeResult.failure(SerdeError.custom("unsupported"))

                override fun serializeStructVariant(
                    name: String,
                    variantIndex: UInt,
                    variant: String,
                    len: Int,
                ): SerdeResult<SerializeStructVariant<String>> =
                    SerdeResult.failure(SerdeError.custom("unsupported"))
            }

        val serResult = wrapper.serialize(serializer)
        assertEquals("sensitive", serResult.getOrNull())

        val dummyDeserializer =
            object : Deserializer {
                private fun <V> unsupported(): SerdeResult<V> =
                    SerdeResult.failure(SerdeError.custom("unsupported"))

                override fun <V> deserializeAny(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeBool(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeI8(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeI16(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeI32(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeI64(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeU8(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeU16(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeU32(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeU64(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeF32(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeF64(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeChar(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeStr(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeString(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeBytes(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeByteBuf(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeOption(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeUnit(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeUnitStruct(
                    name: String,
                    visitor: Visitor<V>,
                ): SerdeResult<V> = unsupported()

                override fun <V> deserializeNewtypeStruct(
                    name: String,
                    visitor: Visitor<V>,
                ): SerdeResult<V> = unsupported()

                override fun <V> deserializeSeq(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeTuple(
                    len: Int,
                    visitor: Visitor<V>,
                ): SerdeResult<V> = unsupported()

                override fun <V> deserializeTupleStruct(
                    name: String,
                    len: Int,
                    visitor: Visitor<V>,
                ): SerdeResult<V> = unsupported()

                override fun <V> deserializeMap(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeStruct(
                    name: String,
                    fields: List<String>,
                    visitor: Visitor<V>,
                ): SerdeResult<V> = unsupported()

                override fun <V> deserializeEnum(
                    name: String,
                    variants: List<String>,
                    visitor: Visitor<V>,
                ): SerdeResult<V> = unsupported()

                override fun <V> deserializeIdentifier(visitor: Visitor<V>): SerdeResult<V> = unsupported()

                override fun <V> deserializeIgnoredAny(visitor: Visitor<V>): SerdeResult<V> = unsupported()
            }

        val deResult = deserializer.deserialize(dummyDeserializer)
        assertEquals("deserialized-secret", deResult.getOrNull()?.value?.secret)
    }
}
