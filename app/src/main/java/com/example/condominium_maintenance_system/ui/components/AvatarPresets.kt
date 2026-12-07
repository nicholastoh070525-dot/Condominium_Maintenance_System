package com.example.condominium_maintenance_system.ui.components

import androidx.annotation.DrawableRes
import com.example.condominium_maintenance_system.R
import com.example.condominium_maintenance_system.data.model.AvatarPresetRules

data class AvatarPresetOption(
    val key: String,
    val label: String,
    @DrawableRes val resourceId: Int
)

val AvatarPresetOptions = listOf(
    AvatarPresetOption("fox", "Fox", R.drawable.avatar_fox),
    AvatarPresetOption("wolf", "Wolf", R.drawable.avatar_wolf),
    AvatarPresetOption("raccoon", "Raccoon", R.drawable.avatar_raccoon),
    AvatarPresetOption("otter", "Otter", R.drawable.avatar_otter),
    AvatarPresetOption("cat", "Cat", R.drawable.avatar_cat),
    AvatarPresetOption("beaver", "Beaver", R.drawable.avatar_beaver)
)

fun avatarPresetOption(key: String?): AvatarPresetOption? =
    AvatarPresetOptions.firstOrNull { it.key == key }

fun avatarPresetFromStorage(value: String?): AvatarPresetOption? =
    avatarPresetOption(AvatarPresetRules.keyFromStorage(value))

fun avatarPhotoFromStorage(value: String?): String? =
    value?.takeUnless { AvatarPresetRules.keyFromStorage(it) != null }
