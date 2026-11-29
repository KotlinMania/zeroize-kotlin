package io.github.kotlinmania.zeroize

import kotlin.jvm.JvmName

/**
 * Auto-deref support interface for deriving [ZeroizeOnDrop].
 */
public interface AssertZeroizeOnDrop {
    /** Invoke zeroize or rely on the type's own drop handler. */
    public fun zeroizeOrOnDrop()
}

/**
 * Auto-deref support interface for deriving [ZeroizeOnDrop] from [Zeroize].
 */
public interface AssertZeroize {
    /** Zeroize this value in place when dropped. */
    public fun zeroizeOrOnDrop()
}

/**
 * No-op `zeroizeOrOnDrop` dispatch for types that already implement [ZeroizeOnDrop].
 */
@JvmName("zeroizeOrOnDropAlready")
public fun <T : ZeroizeOnDrop> T.zeroizeOrOnDrop() {
    atomicFence()
}

/**
 * `zeroizeOrOnDrop` dispatch for types implementing [Zeroize], delegating to [Zeroize.zeroize].
 */
@JvmName("zeroizeOrOnDropDelegate")
public fun <T : Zeroize> T.zeroizeOrOnDrop() {
    zeroize()
}
