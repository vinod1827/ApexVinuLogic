import platform.Foundation.*
import platform.Security.*
import kotlinx.cinterop.*
import platform.CoreFoundation.*

@OptIn(ExperimentalForeignApi::class)
fun test5() {
    val serviceName = "myService"
    val query = mapOf(
        kSecClass to kSecClassGenericPassword,
        kSecAttrService to serviceName
    )
    SecItemAdd(query as CFDictionaryRef?, null)
}
