package com.example.condominium_maintenance_system

import com.example.condominium_maintenance_system.data.model.AvatarPresetRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AvatarPresetRulesTest {
    @Test
    fun storedPresetUsesAndRestoresKnownKey() {
        val stored = AvatarPresetRules.storageValue("fox")

        assertEquals("preset:fox", stored)
        assertEquals("fox", AvatarPresetRules.keyFromStorage(stored))
    }

    @Test
    fun uploadedPhotoUrlDoesNotBecomePreset() {
        assertNull(AvatarPresetRules.keyFromStorage("https://example.com/avatar.jpg"))
        assertNull(AvatarPresetRules.keyFromStorage("preset:unknown"))
    }
}
