package de.ccc.events.postixkiosk.utils

import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

// Found and totally not stolen from pretixPRINT

class LockManager() {
    private val lockMap = mutableMapOf<String, ReentrantLock>()

    fun <T> withLock(name: String, action: (() -> T)) {
        val lock = lockMap.getOrPut(name) { ReentrantLock() }
        lock.withLock {
            action()
        }
    }
}


val lockManager = LockManager()
val usbPermissionLock = ReentrantLock()