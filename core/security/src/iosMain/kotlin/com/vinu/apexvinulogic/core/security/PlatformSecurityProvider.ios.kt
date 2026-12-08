package com.vinu.apexvinulogic.core.security

import com.vinu.apexvinulogic.core.model.AttestationChallenge
import com.vinu.apexvinulogic.core.model.AttestationState
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.DeviceCheck.DCAppAttestService
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.dataUsingEncoding
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData
import kotlin.coroutines.resume
actual class PlatformSecurityProvider {
    actual fun createAttestor(): DeviceAttestor = IosAppAttestAttestor()
    actual fun createTokenStore(): SecureTokenStore = IosKeychainTokenStore()
}

private class IosAppAttestAttestor : DeviceAttestor {

    override suspend fun attestDevice(challenge: AttestationChallenge): AttestationState {
        if (isDeviceCompromised()) {
            return AttestationState.Compromised("Jailbreak heuristics triggered on iOS device")
        }

        val service = DCAppAttestService.sharedService
        if (!service.isSupported()) {
            // iOS Simulator does not have a Secure Enclave; return deterministic dev state
            return AttestationState.Verified(
                sessionToken = "ios_sim_fallback_${challenge.nonce.take(8)}",
                hardwareBacked = false
            )
        }

        return suspendCancellableCoroutine { continuation ->
            service.generateKeyWithCompletionHandler { keyId, error ->
                if (error != null || keyId == null) {
                    continuation.resume(
                        AttestationState.Compromised(error?.localizedDescription ?: "Key generation failed")
                    )
                } else {
                    continuation.resume(
                        AttestationState.Verified(
                            sessionToken = keyId,
                            hardwareBacked = true
                        )
                    )
                }
            }
        }
    }

    override fun isDeviceCompromised(): Boolean {
        val fileManager = NSFileManager.defaultManager
        val suspiciousPaths = listOf(
            "/Applications/Cydia.app",
            "/Library/MobileSubstrate/MobileSubstrate.dylib",
            "/bin/bash",
            "/usr/sbin/sshd"
        )
        return suspiciousPaths.any { fileManager.fileExistsAtPath(it) }
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private class IosKeychainTokenStore : SecureTokenStore {
    private val serviceName = "com.vinu.apexvinulogic.keychain"
    private val accountName = "session_token"

    override fun saveSessionToken(token: String) {
        clearSessionToken()
        val data = NSString.create(string = token).dataUsingEncoding(NSUTF8StringEncoding) ?: return
        val query = mapOf(
            kSecClass to kSecClassGenericPassword,
            kSecAttrService to serviceName,
            kSecAttrAccount to accountName,
            kSecValueData to data,
            kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
        )
        val queryRef = CFBridgingRetain(query) as CFDictionaryRef?
        SecItemAdd(queryRef, null)
        CFBridgingRelease(queryRef)
    }

    @OptIn(BetaInteropApi::class)
    override fun getSessionToken(): String? = memScoped {
        val query = mapOf(
            kSecClass to kSecClassGenericPassword,
            kSecAttrService to serviceName,
            kSecAttrAccount to accountName,
            kSecReturnData to kCFBooleanTrue,
            kSecMatchLimit to kSecMatchLimitOne
        )

        val result = alloc<CFTypeRefVar>()
        val queryRef = CFBridgingRetain(query) as CFDictionaryRef?
        val status = SecItemCopyMatching(queryRef, result.ptr)
        CFBridgingRelease(queryRef)
        
        if (status == errSecSuccess) {
            // Need to bridge CFTypeRef back to NSData/Kotlin Object
            val cfData = result.value
            val data = CFBridgingRelease(cfData) as? NSData ?: return null
            NSString.create(data = data, encoding = NSUTF8StringEncoding)?.toString()
        } else {
            null
        }
    }

    override fun clearSessionToken() {
        val query = mapOf(
            kSecClass to kSecClassGenericPassword,
            kSecAttrService to serviceName,
            kSecAttrAccount to accountName
        )
        val queryRef = CFBridgingRetain(query) as CFDictionaryRef?
        SecItemDelete(queryRef)
        CFBridgingRelease(queryRef)
    }
}