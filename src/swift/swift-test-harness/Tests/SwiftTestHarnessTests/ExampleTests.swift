import Testing
import Zeroize

@Suite("Zeroize Nullable Callback Tests")
struct ZeroizeNullableCallbackTests {
    @Test("Volatile write preserves a nil callback result and calls once")
    func volatileWritePreservesNil() {
        var calls = 0
        let result = volatileWrite {
            calls += 1
            return nil
        }
        #expect(calls == 1)
        #expect(result == nil)
    }
}
