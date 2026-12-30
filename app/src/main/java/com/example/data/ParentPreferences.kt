package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.parentPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "helptume_parent_prefs"
)

class ParentPreferences(private val context: Context) {

    private object Keys {
        val AGE_YEARS = intPreferencesKey("age_years")
        val NICKNAME = stringPreferencesKey("nickname")
        val SHORT_ANSWERS = booleanPreferencesKey("short_answers")
        val PRIVACY_GUARD = booleanPreferencesKey("privacy_guard")
        val TOTAL_STARS = intPreferencesKey("total_stars")
        val TOTAL_BUMPS = intPreferencesKey("total_bumps")
        val MOOD_ID = stringPreferencesKey("mood_id")
        val ACTIVE_FRIEND_ID = stringPreferencesKey("active_friend_id")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val KID_PROFILE = stringPreferencesKey("kid_profile")
        val COLOR_ID = stringPreferencesKey("color_id")
        val APP_MODE = stringPreferencesKey("app_mode")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val ROMANIA_COUNTY_CODE = stringPreferencesKey("romania_county_code")
        val PARENT_NAME = stringPreferencesKey("parent_name")
        val PARENT_PHONE = stringPreferencesKey("parent_phone")
        val PARENT_BACKUP_PHONE = stringPreferencesKey("parent_backup_phone")
        val PARENT_EMERGENCY_NOTE = stringPreferencesKey("parent_emergency_note")
    }

    val settingsFlow: Flow<ParentSettings> = context.parentPrefsDataStore.data.map { prefs ->
        val profile = KidProfile.fromId(prefs[Keys.KID_PROFILE]) ?: KidProfile.BOY
        val color = prefs[Keys.COLOR_ID]?.let { KidColorOption.fromId(it) }
            ?: KidColorOption.defaultFor(profile)
        ParentSettings(
            ageYears = (prefs[Keys.AGE_YEARS] ?: 12).coerceIn(4, 17),
            nickname = prefs[Keys.NICKNAME].orEmpty(),
            shortAnswersOnly = prefs[Keys.SHORT_ANSWERS] ?: false,
            privacyGuardEnabled = prefs[Keys.PRIVACY_GUARD] ?: true,
            totalStars = prefs[Keys.TOTAL_STARS] ?: 0,
            totalBumps = prefs[Keys.TOTAL_BUMPS] ?: 0,
            mood = KidMood.fromId(prefs[Keys.MOOD_ID]),
            activeFriend = TumeFriend.fromId(prefs[Keys.ACTIVE_FRIEND_ID]),
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            kidProfile = profile,
            selectedColor = color,
            appMode = AppMode.fromId(prefs[Keys.APP_MODE]),
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "ro",
            romaniaCountyCode = prefs[Keys.ROMANIA_COUNTY_CODE].orEmpty(),
            parentName = prefs[Keys.PARENT_NAME].orEmpty(),
            parentPhone = prefs[Keys.PARENT_PHONE].orEmpty(),
            parentBackupPhone = prefs[Keys.PARENT_BACKUP_PHONE].orEmpty(),
            parentEmergencyNote = prefs[Keys.PARENT_EMERGENCY_NOTE].orEmpty(),
        )
    }

    suspend fun completeOnboarding(
        profile: KidProfile,
        color: KidColorOption,
        ageYears: Int,
        languageCode: String = "ro",
        romaniaCountyCode: String = "",
    ) {
        context.parentPrefsDataStore.edit { prefs ->
            prefs[Keys.KID_PROFILE] = profile.id
            prefs[Keys.COLOR_ID] = color.id
            prefs[Keys.AGE_YEARS] = ageYears.coerceIn(4, 17)
            prefs[Keys.LANGUAGE_CODE] = languageCode.trim().lowercase().ifBlank { "ro" }
            prefs[Keys.ROMANIA_COUNTY_CODE] = romaniaCountyCode.trim().uppercase()
            prefs[Keys.ONBOARDING_DONE] = true
        }
    }

    suspend fun setRomaniaCountyCode(countyCode: String) {
        context.parentPrefsDataStore.edit { prefs ->
            prefs[Keys.ROMANIA_COUNTY_CODE] = countyCode.trim().uppercase()
        }
    }

    suspend fun setLanguageCode(languageCode: String) {
        context.parentPrefsDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = languageCode.trim().lowercase().ifBlank { "ro" }
        }
    }

    suspend fun setKidProfileAndColor(profile: KidProfile, color: KidColorOption) {
        context.parentPrefsDataStore.edit { prefs ->
            prefs[Keys.KID_PROFILE] = profile.id
            prefs[Keys.COLOR_ID] = color.id
        }
    }

    suspend fun setSelectedColor(color: KidColorOption) {
        context.parentPrefsDataStore.edit { prefs ->
            prefs[Keys.COLOR_ID] = color.id
        }
    }

    suspend fun setAgeYears(ageYears: Int) {
        context.parentPrefsDataStore.edit { it[Keys.AGE_YEARS] = ageYears.coerceIn(4, 17) }
    }

    suspend fun setNickname(nickname: String) {
        val cleaned = nickname.trim().take(24)
        context.parentPrefsDataStore.edit { it[Keys.NICKNAME] = cleaned }
    }

    suspend fun setShortAnswersOnly(enabled: Boolean) {
        context.parentPrefsDataStore.edit { it[Keys.SHORT_ANSWERS] = enabled }
    }

    suspend fun setPrivacyGuardEnabled(enabled: Boolean) {
        context.parentPrefsDataStore.edit { it[Keys.PRIVACY_GUARD] = enabled }
    }

    suspend fun setMood(mood: KidMood) {
        context.parentPrefsDataStore.edit { it[Keys.MOOD_ID] = mood.id }
    }

    suspend fun setActiveFriend(friend: TumeFriend) {
        context.parentPrefsDataStore.edit { it[Keys.ACTIVE_FRIEND_ID] = friend.id }
    }

    suspend fun recordBump() {
        context.parentPrefsDataStore.edit { prefs ->
            prefs[Keys.TOTAL_BUMPS] = (prefs[Keys.TOTAL_BUMPS] ?: 0) + 1
            prefs[Keys.TOTAL_STARS] = (prefs[Keys.TOTAL_STARS] ?: 0) + 1
        }
    }

    suspend fun setAppMode(mode: AppMode) {
        context.parentPrefsDataStore.edit { it[Keys.APP_MODE] = mode.id }
    }

    suspend fun addStars(count: Int) {
        if (count <= 0) return
        context.parentPrefsDataStore.edit { prefs ->
            val current = prefs[Keys.TOTAL_STARS] ?: 0
            prefs[Keys.TOTAL_STARS] = current + count
        }
    }

    suspend fun saveEmergencyContact(
        parentName: String,
        parentPhone: String,
        parentBackupPhone: String,
        childName: String,
        note: String,
    ) {
        val cleanParentName = parentName.trim().take(40)
        val cleanPhone = parentPhone.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' }.trim().take(24)
        val cleanBackup = parentBackupPhone.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' }.trim().take(24)
        val cleanChildName = childName.trim().take(24)
        val cleanNote = note.trim().take(120)
        context.parentPrefsDataStore.edit { prefs ->
            prefs[Keys.PARENT_NAME] = cleanParentName
            prefs[Keys.PARENT_PHONE] = cleanPhone
            prefs[Keys.PARENT_BACKUP_PHONE] = cleanBackup
            prefs[Keys.NICKNAME] = cleanChildName
            prefs[Keys.PARENT_EMERGENCY_NOTE] = cleanNote
        }
    }
}
