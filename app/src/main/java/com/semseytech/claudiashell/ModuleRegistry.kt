package com.semseytech.claudiashell

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Tracks the currently active module.
 * If null, the launcher stays in Minimal Mode.
 */
object ModuleRegistry {
    var activeModule by mutableStateOf<LauncherModule?>(null)
    
    fun revertToMinimalMode() {
        activeModule = null
    }
}
