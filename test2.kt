import platform.Foundation.*
import platform.Security.*
import kotlinx.cinterop.*
import platform.CoreFoundation.*

@OptIn(ExperimentalForeignApi::class)
fun test2() {
    val query = mapOf(
        kSecClass to kSecClassGenericPassword,
        kSecAttrService to "myService"
    )
    val queryRef = CFBridgingRetain(query) as CFDictionaryRef?
    SecItemAdd(queryRef, null)
    CFBridgingRelease(queryRef)
}
