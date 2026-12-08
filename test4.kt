import platform.Foundation.*
import platform.Security.*
import kotlinx.cinterop.*
import platform.CoreFoundation.*

@OptIn(ExperimentalForeignApi::class)
fun test4() {
    val query = mutableMapOf<CFStringRef?, Any?>()
    query[kSecClass] = kSecClassGenericPassword
    query[kSecAttrService] = "myService"
    
    val nsDict = query as NSDictionary
    SecItemAdd(nsDict as CFDictionaryRef?, null)
}
