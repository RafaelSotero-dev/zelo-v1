package org.zelo.app.profile

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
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
        val version = root.strictInt("version")
        val appIds = root.strictStringArray("appIds")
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
            emergency[category] = categoryObject.strictString(key)
        }
        val candidate = Profile(
            version = version,
            appIds = appIds,
            iconSizeDp = root.strictInt("iconSizeDp"),
            contacts = root.strictStringArray("contacts"),
            emergencyNumbers = emergency,
        )
        return validate(candidate)
    } catch (e: InvalidProfileException) {
        throw e
    } catch (e: JSONException) {
        throw InvalidProfileException("Malformed profile")
    }
}

private fun JSONObject.strictInt(key: String): Int {
    val value = get(key)
    if (value !is Int && value !is Long) throw InvalidProfileException("Invalid $key type")
    val longValue = (value as Number).toLong()
    if (longValue < Int.MIN_VALUE || longValue > Int.MAX_VALUE) {
        throw InvalidProfileException("Invalid $key value")
    }
    return longValue.toInt()
}

private fun JSONObject.strictString(key: String): String {
    val value = get(key)
    if (value !is String) throw InvalidProfileException("Invalid $key type")
    return value
}

private fun JSONObject.strictStringArray(key: String): List<String> {
    val array = getJSONArray(key)
    return List(array.length()) { index ->
        val value = array.get(index)
        if (value !is String) throw InvalidProfileException("Invalid $key item type")
        value
    }
}
