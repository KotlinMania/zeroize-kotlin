// port-lint: source x86.rs
/**
 * [io.github.kotlinmania.zeroize.Zeroize] implementations for x86 SIMD registers.
 *
 * Upstream `x86.rs` implements `Zeroize` via `volatile_write` and `atomic_fence`
 * for `core::arch::x86` / `core::arch::x86_64` vector register types (`__m128`,
 * `__m128d`, `__m128i`, `__m256`, `__m256d`, `__m256i`, `__m512`, `__m512d`, `__m512i`).
 * `rust-lang-kotlin` does not expose `core.arch.x86` hardware SIMD register
 * intrinsics in Kotlin Multiplatform common code.
 */
package io.github.kotlinmania.zeroize.x86
