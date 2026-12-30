package org.zelo.app.profile

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** A validated, immutable snapshot of the caregiver-configured launcher profile. */
data class Profile(
    val version: Int = CURRENT_VERSION,
    val appIds: List<String> = emptyList(),
    val iconSizeDp: Int = DEFAULT_ICON_SIZE_DP,
    val contacts: List<String> = emptyList(),
    val emergencyNumbers: Map<EmergencyCategory, String> = emptyMap(),
) {
    companion object {
        const val CURRENT_VERSION = 1
        const val DEFAULT_ICON_SIZE_DP = 64
        const val MIN_ICON_SIZE_DP = 56
        const val MAX_ICON_SIZE_DP = 160
    }
}

enum class EmergencyCategory { POLICE, FIRE, AMBULANCE, CIVIL_DEFENSE }

class InvalidProfileException(message: String) : Exception(message)

/**
 * Stores a single versioned JSON document, replacing it atomically. Invalid or
 * unsupported data never escapes as a profile; load falls back to the safe
 * default and repairs corrupt storage on disk.
 */
class ProfileRepository(context: Context) {
    private val file = File(context.filesDir, PROFILE_FILE)
    private val context = context.applicationContext

    @Synchronized
    fun load(): Profile {
        if (!file.exists()) return Profile()
        return try {
            val parsed = decode(file.readText(Charsets.UTF_8))
            parsed
        } catch (_: Exception) {
            // Do not publish partial data. Preserve the bad file for diagnosis,
            // then restore a usable, validated default for the next restart.
            runCatching { file.renameTo(File(contextBackupDir(), "$PROFILE_FILE.corrupt")) }
            val fallback = Profile()
            runCatching { write(fallback) }
            fallback
        }
    }

    @Synchronized
    @Throws(InvalidProfileException::class, IOException::class)
    fun save(candidate: Profile): Profile {
        val validated = validate(candidate)
        write(validated)
        return validated
    }

    private fun contextBackupDir() = file.parentFile ?: File(".")

    private fun write(profile: Profile) {
        val temp = File(file.parentFile, "$PROFILE_FILE.tmp")
        try {
            temp.writeText(encode(profile), Charsets.UTF_8)
            try {
                Files.move(
                    temp.toPath(),
                    file.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING,
                )
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            if (temp.exists()) temp.delete()
        }
    }
}

fun validate(profile: Profile): Profile {
    if (profile.version != Profile.CURRENT_VERSION) {
        throw InvalidProfileException("Unsupported profile version")
    }
    if (profile.iconSizeDp !in Profile.MIN_ICON_SIZE_DP..Profile.MAX_ICON_SIZE_DP) {
        throw InvalidProfileException("Icon size is outside the supported range")
    }
    if (profile.appIds.any { it.isBlank() || it.length > 255 || it.any(Char::isWhitespace) }) {
        throw InvalidProfileException("Invalid app identifier")
    }
    if (profile.appIds.size != profile.appIds.toSet().size) {
        throw InvalidProfileException("Duplicate app identifiers")
    }
    if (profile.contacts.any { it.isBlank() || it.length > 255 } ||
        profile.contacts.size != profile.contacts.toSet().size
    ) {
        throw InvalidProfileException("Invalid or duplicate contact identifier")
    }
    for ((category, number) in profile.emergencyNumbers) {
        if (number.isBlank() || number.length > 64 || number.any { it.isISOControl() }) {
            throw InvalidProfileException("Invalid configured number for $category")
        }
    }
    return profile.copy(
        appIds = profile.appIds.toList(),
        contacts = profile.contacts.toList(),
        emergencyNumbers = profile.emergencyNumbers.toMap(),
    )
}

private const val PROFILE_FILE = "profile.json"

private fun encode(profile: Profile): String = JSONObject().apply {
    put("version", profile.version)
    put("appIds", JSONArray(profile.appIds))
    put("iconSizeDp", profile.iconSizeDp)
    put("contacts", JSONArray(profile.contacts))
    put("emergencyNumbers", JSONObject().apply {
        profile.emergencyNumbers.forEach { (category, number) -> put(category.name, number) }
    })
}.toString()

private fun decode(json: String): Profile {
    try {
        val root = JSONObject(json)
        val categoryObject = root.getJSONObject("emergencyNumbers")
        val emergency = mutableMapOf<EmergencyCategory, String>()
        val keys = categoryObject.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val category = try {
                EmergencyCategory.valueOf(key)
            } catch (_: IllegalArgumentException) {
                throw InvalidProfileException("Unknown emergency category")
            }
            emergency[category] = categoryObject.getString(key)
        }
        val candidate = Profile(
            version = root.getInt("version"),
            appIds = root.getJSONArray("appIds").strings(),
            iconSizeDp = root.getInt("iconSizeDp"),
            contacts = root.getJSONArray("contacts").strings(),
            emergencyNumbers = emergency,
        )
        return validate(candidate)
    } catch (e: InvalidProfileException) {
        throw e
    } catch (e: JSONException) {
        throw InvalidProfileException("Malformed profile")
    }
}

private fun JSONArray.strings(): List<String> = List(length()) { index ->
    getString(index)
}
