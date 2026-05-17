package com.semseytech.claudiashell

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Core interface for Claudia Shell modules.
 * This is the only way modules can interact with the core.
 */
interface LauncherModule {
    val id: String
    val name: String
    
    /**
     * Called when the module is initialized.
     */
    fun onInitialize()
    
    /**
     * Called when the module is disabled or uninstalled.
     */
    fun onDestroy()
    
    /**
     * Provides a surface to be rendered on the homescreen.
     * Modules can override the entire homescreen if active.
     */
    @Composable
    fun HomescreenSurface(modifier: Modifier)
    
    /**
     * Provides a settings page for the module.
     */
    @Composable
    fun SettingsPage()
}
