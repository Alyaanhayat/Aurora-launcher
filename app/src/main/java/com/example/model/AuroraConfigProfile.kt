package com.example.model

enum class ConfigAvatarPreset(
    val label: String,
    val startColorHex: Long,
    val endColorHex: Long
) {
    PERSONAL("Personal", 0xFF6750A4, 0xFF9C27B0),
    WORK("Work", 0xFF1565C0, 0xFF00ACC1),
    GAMING("Gaming", 0xFFD81B60, 0xFFFF6D00),
    MINIMAL("Minimal", 0xFF37474F, 0xFF607D8B),
    CREATIVE("Creative", 0xFFAD1457, 0xFF7B1FA2),
    NIGHT("Night", 0xFF1A237E, 0xFF311B92),
    NATURE("Nature", 0xFF2E7D32, 0xFF00897B),
    FOCUS("Focus", 0xFFE65100, 0xFFF9A825)
}

data class AuroraConfigProfile(
    val id: String,
    val name: String,
    val subtitle: String = "",
    val avatarPreset: ConfigAvatarPreset = ConfigAvatarPreset.PERSONAL,
    val customAvatarPath: String? = null,
    val preferences: LauncherPreferences = LauncherPreferences()
)

data class AuroraConfigsState(
    val profiles: List<AuroraConfigProfile> = emptyList(),
    val activeProfileId: String = ""
) {
    val activeProfile: AuroraConfigProfile?
        get() = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.firstOrNull()
}
