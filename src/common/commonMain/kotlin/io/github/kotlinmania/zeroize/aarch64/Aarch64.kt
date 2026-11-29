// port-lint: source aarch64.rs
/**
 * [io.github.kotlinmania.zeroize.Zeroize] implementations for ARM64 SIMD registers.
 *
 * Upstream `aarch64.rs` implements `Zeroize` via `volatile_write` and `atomic_fence`
 * for `core::arch::aarch64` NEON vector register types (`uint8x8_t`, `uint8x16_t`,
 * `uint16x4_t`, `uint16x8_t`, `uint32x2_t`, `uint32x4_t`, `uint64x1_t`, `uint64x2_t`).
 * `rust-lang-kotlin` does not expose `core.arch.aarch64` hardware SIMD register
 * intrinsics in Kotlin Multiplatform common code.
 */
package io.github.kotlinmania.zeroize.aarch64
