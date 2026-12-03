package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import com.example.model.AuroraConfigProfile
import com.example.model.ConfigAvatarPreset
import com.example.model.LauncherPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class ConfigImportResult(
    val importedProfiles: List<AuroraConfigProfile>,
    val isBundle: Boolean
)

object AuroraConfigFileHelper {
    const val CONFIG_FORMAT_ID = "aurora.launcher.config"
    const val CONFIG_EXTENSION = ".config"
    private const val MAX_CONFIG_BYTES = 4 * 1024 * 1024 // 4 MB safety cap

    fun suggestedFileName(baseName: String): String {
        val sanitized = baseName.trim()
            .replace(Regex("[^A-Za-z0-9_\\- ]"), "")
            .replace(Regex("\\s+"), "_")
            .take(40)
            .ifBlank { "AuroraProfile" }
        return "$sanitized$CONFIG_EXTENSION"
    }

    fun encodeSingleProfile(
        profile: AuroraConfigProfile,
        preferencesToJson: (LauncherPreferences) -> JSONObject
    ): String {
        val root = JSONObject().apply {
            put("format", CONFIG_FORMAT_ID)
            put("version", 1)
            put("app", "Aurora Launcher")
            put("type", "single_profile")
            put("exportedAt", System.currentTimeMillis())
            put("profile", encodeProfileObject(profile, preferencesToJson))
        }
        return root.toString(2)
    }

    fun encodeBundle(
        profiles: List<AuroraConfigProfile>,
        activeProfileId: String,
        preferencesToJson: (LauncherPreferences) -> JSONObject
    ): String {
        val arr = JSONArray()
        profiles.forEach { profile ->
            arr.put(encodeProfileObject(profile, preferencesToJson))
        }
        val activeName = profiles.firstOrNull { it.id == activeProfileId }?.name ?: ""
        val root = JSONObject().apply {
            put("format", CONFIG_FORMAT_ID)
            put("version", 1)
            put("app", "Aurora Launcher")
            put("type", "bundle")
            put("exportedAt", System.currentTimeMillis())
            put("activeProfileName", activeName)
            put("profiles", arr)
        }
        return root.toString(2)
    }

    private fun encodeProfileObject(
        profile: AuroraConfigProfile,
        preferencesToJson: (LauncherPreferences) -> JSONObject
    ): JSONObject {
        val avatarBase64 = profile.customAvatarPath?.let { path ->
            runCatching {
                val file = File(path)
                if (file.exists() && file.length() in 1L..1_500_000L) {
                    Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
                } else {
                    null
                }
            }.getOrNull()
        }

        return JSONObject().apply {
            put("name", profile.name)
            put("subtitle", profile.subtitle)
            put("avatarPreset", profile.avatarPreset.name)
            if (!avatarBase64.isNullOrBlank()) {
                put("avatarImageBase64", avatarBase64)
            }
            put("preferences", preferencesToJson(profile.preferences))
        }
    }

    fun createShareIntent(
        context: Context,
        fileName: String,
        encodedJson: String
    ): Intent? {
        val finalName = if (fileName.endsWith(CONFIG_EXTENSION, ignoreCase = true)) {
            fileName
        } else {
            "$fileName$CONFIG_EXTENSION"
        }
        val shareDir = File(context.cacheDir, "shared_configs").apply { mkdirs() }
        // Clean stale temp .config files older than 2 hours
        val cutoff = System.currentTimeMillis() - 2 * 60 * 60 * 1000L
        shareDir.listFiles()?.forEach { f ->
            if (f.lastModified() < cutoff) {
                runCatching { f.delete() }
            }
        }

        val outFile = File(shareDir, finalName)
        runCatching {
            outFile.writeText(encodedJson, Charsets.UTF_8)
        }.onFailure { return null }

        val uri = runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        }.getOrNull() ?: return null

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, finalName)
            putExtra(Intent.EXTRA_TEXT, "Aurora ConFigs file ($finalName). Open in Aurora Launcher to import.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share $finalName").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun decodeFromUri(
        context: Context,
        uri: Uri,
        fallbackPrefs: LauncherPreferences,
        preferencesFromJson: (JSONObject, LauncherPreferences) -> LauncherPreferences
    ): Result<ConfigImportResult> {
        return runCatching {
            val rawText = context.contentResolver.openInputStream(uri)?.use { stream ->
                val bytes = stream.readNBytesCompat(MAX_CONFIG_BYTES)
                bytes.toString(Charsets.UTF_8)
            } ?: throw IllegalArgumentException("Could not open selected .config file.")

            val obj = JSONObject(rawText)
            val format = obj.optString("format", "")
            if (format != CONFIG_FORMAT_ID) {
                throw IllegalArgumentException("Selected file is not a valid Aurora .config file.")
            }

            val type = obj.optString("type", "single_profile")
            val avatarsDir = File(context.filesDir, "aurora_config_avatars").apply { mkdirs() }

            if (type == "bundle") {
                val arr = obj.optJSONArray("profiles")
                    ?: throw IllegalArgumentException("Bundle .config file contains no profiles.")
                val list = mutableListOf<AuroraConfigProfile>()
                for (i in 0 until arr.length()) {
                    val itemObj = arr.optJSONObject(i) ?: continue
                    list.add(
                        decodeProfileObject(
                            obj = itemObj,
                            avatarsDir = avatarsDir,
                            fallbackPrefs = fallbackPrefs,
                            preferencesFromJson = preferencesFromJson
                        )
                    )
                }
                if (list.isEmpty()) {
                    throw IllegalArgumentException("Bundle .config file contains no readable profiles.")
                }
                ConfigImportResult(importedProfiles = list, isBundle = true)
            } else {
                val profileObj = obj.optJSONObject("profile")
                    ?: throw IllegalArgumentException("Missing profile data in .config file.")
                val decoded = decodeProfileObject(
                    obj = profileObj,
                    avatarsDir = avatarsDir,
                    fallbackPrefs = fallbackPrefs,
                    preferencesFromJson = preferencesFromJson
                )
                ConfigImportResult(importedProfiles = listOf(decoded), isBundle = false)
            }
        }
    }

    private fun decodeProfileObject(
        obj: JSONObject,
        avatarsDir: File,
        fallbackPrefs: LauncherPreferences,
        preferencesFromJson: (JSONObject, LauncherPreferences) -> LauncherPreferences
    ): AuroraConfigProfile {
        val id = "config_${UUID.randomUUID().toString().take(8)}"
        val name = obj.optString("name", "Imported ConFig").trim().ifBlank { "Imported ConFig" }
        val subtitle = obj.optString("subtitle", "Imported via .config").trim()
        val presetName = obj.optString("avatarPreset", ConfigAvatarPreset.PERSONAL.name)
        val preset = runCatching { ConfigAvatarPreset.valueOf(presetName) }
            .getOrDefault(ConfigAvatarPreset.PERSONAL)
        val prefsObj = obj.optJSONObject("preferences")
        val prefs = if (prefsObj != null) {
            preferencesFromJson(prefsObj, fallbackPrefs)
        } else {
            fallbackPrefs
        }

        val customPath = obj.optString("avatarImageBase64", "").takeIf { it.isNotBlank() }?.let { b64 ->
            runCatching {
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                if (bytes.isNotEmpty()) {
                    val outFile = File(avatarsDir, "${id}_${System.currentTimeMillis()}.jpg")
                    outFile.writeBytes(bytes)
                    outFile.absolutePath
                } else null
            }.getOrNull()
        }

        return AuroraConfigProfile(
            id = id,
            name = name,
            subtitle = subtitle,
            avatarPreset = preset,
            customAvatarPath = customPath,
            preferences = prefs
        )
    }

    private fun java.io.InputStream.readNBytesCompat(maxBytes: Int): ByteArray {
        val buffer = ByteArray(8192)
        val out = java.io.ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = read(buffer)
            if (read <= 0) break
            total += read
            if (total > maxBytes) {
                throw IllegalArgumentException("This .config file is larger than 4 MB.")
            }
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }
}
