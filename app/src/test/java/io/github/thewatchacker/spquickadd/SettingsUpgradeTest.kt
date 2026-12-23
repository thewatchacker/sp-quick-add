package io.github.thewatchacker.spquickadd

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Runs the real upgrade code against an in-memory stand-in for the phone's settings. */
class SettingsUpgradeTest {

    @Test
    fun a020ProjectIdBecomesMyProjectAndStaysTheDefault() {
        val prefs = FakePrefs(mutableMapOf("project_id" to "wkndAbc123", "start_with_voice" to true))
        val settings = Settings(prefs)
        assertEquals(listOf(Projects.INBOX, Project("wkndAbc123", "My project")), settings.projects)
        assertEquals("wkndAbc123", settings.defaultProjectId)
        assertFalse(prefs.contains("project_id"))
        // A second start reads the same list rather than upgrading again.
        assertEquals(settings.projects, Settings(prefs).projects)
    }

    @Test
    fun a020InboxSettingAddsNothing() {
        val settings = Settings(FakePrefs(mutableMapOf("project_id" to "INBOX_PROJECT")))
        assertEquals(listOf(Projects.INBOX), settings.projects)
        assertEquals(TaskLink.INBOX_PROJECT_ID, settings.defaultProjectId)
    }

    private class FakePrefs(val map: MutableMap<String, Any?>) : SharedPreferences {
        override fun getAll(): MutableMap<String, *> = map
        override fun getString(key: String, defValue: String?) = map[key] as String? ?: defValue
        override fun getStringSet(key: String, defValues: MutableSet<String>?) = defValues
        override fun getInt(key: String, defValue: Int) = map[key] as Int? ?: defValue
        override fun getLong(key: String, defValue: Long) = map[key] as Long? ?: defValue
        override fun getFloat(key: String, defValue: Float) = map[key] as Float? ?: defValue
        override fun getBoolean(key: String, defValue: Boolean) = map[key] as Boolean? ?: defValue
        override fun contains(key: String) = map.containsKey(key)
        override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            val puts = mutableMapOf<String, Any?>()
            val removes = mutableSetOf<String>()
            override fun putString(key: String, value: String?) = apply { puts[key] = value }
            override fun putStringSet(key: String, values: MutableSet<String>?) = apply { puts[key] = values }
            override fun putInt(key: String, value: Int) = apply { puts[key] = value }
            override fun putLong(key: String, value: Long) = apply { puts[key] = value }
            override fun putFloat(key: String, value: Float) = apply { puts[key] = value }
            override fun putBoolean(key: String, value: Boolean) = apply { puts[key] = value }
            override fun remove(key: String) = apply { removes += key }
            override fun clear() = apply { removes += map.keys }
            override fun commit(): Boolean { apply(); return true }
            override fun apply() { removes.forEach { map.remove(it) }; map.putAll(puts) }
        }
    }
}
