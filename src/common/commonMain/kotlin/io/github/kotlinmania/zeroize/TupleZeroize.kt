package io.github.kotlinmania.zeroize

/**
 * Single-element tuple wrapper implementing [Zeroize] and [ZeroizeOnDrop] by
 * delegating to its inner [Zeroize] component.
 */
public open class Tuple1<A : Zeroize>(
    public var field0: A,
) : Zeroize,
    ZeroizeOnDrop {
    override fun zeroize() {
        field0.zeroize()
    }
}

/**
 * Zeroize both components of a [Pair] by delegating each to its own [Zeroize]
 * implementation.
 */
public fun <A : Zeroize, B : Zeroize> Pair<A, B>.zeroize() {
    first.zeroize()
    second.zeroize()
}

/**
 * Zeroize all three components of a [Triple] by delegating each to its own
 * [Zeroize] implementation.
 */
public fun <A : Zeroize, B : Zeroize, C : Zeroize> Triple<A, B, C>.zeroize() {
    first.zeroize()
    second.zeroize()
    third.zeroize()
}

/** Zeroize 4 tuple components in declaration order. */
public fun <A : Zeroize, B : Zeroize, C : Zeroize, D : Zeroize> zeroizeTuple(
    a: A,
    b: B,
    c: C,
    d: D,
) {
    a.zeroize()
    b.zeroize()
    c.zeroize()
    d.zeroize()
}

/** Zeroize 5 tuple components in declaration order. */
public fun <A : Zeroize, B : Zeroize, C : Zeroize, D : Zeroize, E : Zeroize> zeroizeTuple(
    a: A,
    b: B,
    c: C,
    d: D,
    e: E,
) {
    a.zeroize()
    b.zeroize()
    c.zeroize()
    d.zeroize()
    e.zeroize()
}

/** Zeroize 6 tuple components in declaration order. */
public fun <A : Zeroize, B : Zeroize, C : Zeroize, D : Zeroize, E : Zeroize, F : Zeroize> zeroizeTuple(
    a: A,
    b: B,
    c: C,
    d: D,
    e: E,
    f: F,
) {
    a.zeroize()
    b.zeroize()
    c.zeroize()
    d.zeroize()
    e.zeroize()
    f.zeroize()
}

/** Zeroize 7 tuple components in declaration order. */
public fun <A : Zeroize, B : Zeroize, C : Zeroize, D : Zeroize, E : Zeroize, F : Zeroize, G : Zeroize> zeroizeTuple(
    a: A,
    b: B,
    c: C,
    d: D,
    e: E,
    f: F,
    g: G,
) {
    a.zeroize()
    b.zeroize()
    c.zeroize()
    d.zeroize()
    e.zeroize()
    f.zeroize()
    g.zeroize()
}

/** Zeroize 8 tuple components in declaration order. */
public fun <A : Zeroize, B : Zeroize, C : Zeroize, D : Zeroize, E : Zeroize, F : Zeroize, G : Zeroize, H : Zeroize> zeroizeTuple(
    a: A,
    b: B,
    c: C,
    d: D,
    e: E,
    f: F,
    g: G,
    h: H,
) {
    a.zeroize()
    b.zeroize()
    c.zeroize()
    d.zeroize()
    e.zeroize()
    f.zeroize()
    g.zeroize()
    h.zeroize()
}

/** Zeroize 9 tuple components in declaration order. */
public fun <
    A : Zeroize,
    B : Zeroize,
    C : Zeroize,
    D : Zeroize,
    E : Zeroize,
    F : Zeroize,
    G : Zeroize,
    H : Zeroize,
    I : Zeroize,
> zeroizeTuple(
    a: A,
    b: B,
    c: C,
    d: D,
    e: E,
    f: F,
    g: G,
    h: H,
    i: I,
) {
    a.zeroize()
    b.zeroize()
    c.zeroize()
    d.zeroize()
    e.zeroize()
    f.zeroize()
    g.zeroize()
    h.zeroize()
    i.zeroize()
}

/** Zeroize 10 tuple components in declaration order. */
public fun <
    A : Zeroize,
    B : Zeroize,
    C : Zeroize,
    D : Zeroize,
    E : Zeroize,
    F : Zeroize,
    G : Zeroize,
    H : Zeroize,
    I : Zeroize,
    J : Zeroize,
> zeroizeTuple(
    a: A,
    b: B,
    c: C,
    d: D,
    e: E,
    f: F,
    g: G,
    h: H,
    i: I,
    j: J,
) {
    a.zeroize()
    b.zeroize()
    c.zeroize()
    d.zeroize()
    e.zeroize()
    f.zeroize()
    g.zeroize()
    h.zeroize()
    i.zeroize()
    j.zeroize()
}
