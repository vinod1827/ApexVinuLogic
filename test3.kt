import platform.Foundation.*
import platform.Security.*
import kotlinx.cinterop.*
import platform.CoreFoundation.*

@OptIn(ExperimentalForeignApi::class)
fun test3() {
    val query = mutableMapOf<CFStringRef?, Any?>()
    query[kSecClass] = kSecClassGenericPassword
    query[kSecAttrService] = "myService"
    
    val nsDict = query as NSDictionary
    val queryRef = CFBridgingRetain(nsDict) as CFDictionaryRef?
    SecItemAdd(queryRef, null)
    CFBridgingRelease(queryRef)
}
