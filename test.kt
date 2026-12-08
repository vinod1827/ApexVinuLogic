import platform.Foundation.*
import platform.Security.*
import kotlinx.cinterop.*
import platform.CoreFoundation.*

fun test() {
    val query = CFDictionaryCreateMutable(null, 5, null, null)
    CFDictionaryAddValue(query, kSecClass, CFBridgingRetain(kSecClassGenericPassword))
}
