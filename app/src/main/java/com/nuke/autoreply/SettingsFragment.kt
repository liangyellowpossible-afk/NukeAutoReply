package com.nuke.autoreply

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.preference.PreferenceManager
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import de.robv.android.xposed.XposedBridge

class SettingsFragment : PreferenceFragmentCompat() {

    private lateinit var prefs: SharedPreferences

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)
        prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())

        val enabledPref = findPreference<SwitchPreferenceCompat>("enabled")
        enabledPref?.setOnPreferenceChangeListener { _, newValue ->
            XposedBridge.log("NukeAutoReply: Module enabled = $newValue")
            true
        }

        val targetNamesPref = findPreference<EditTextPreference>("target_names")
        targetNamesPref?.setOnPreferenceChangeListener { _, newValue ->
            XposedBridge.log("NukeAutoReply: Target names = $newValue")
            true
        }

        val targetWxidsPref = findPreference<EditTextPreference>("target_wxids")
        targetWxidsPref?.setOnPreferenceChangeListener { _, newValue ->
            XposedBridge.log("NukeAutoReply: Target wxids = $newValue")
            true
        }

        val delayPref = findPreference<EditTextPreference>("reply_delay")
        delayPref?.setOnPreferenceChangeListener { _, newValue ->
            newValue.toString().toIntOrNull()?.let { 
                if (it in 100..10000) true else false
            } ?: false
        }

        val intervalPref = findPreference<EditTextPreference>("active_interval")
        intervalPref?.setOnPreferenceChangeListener { _, newValue ->
            newValue.toString().toIntOrNull()?.let { 
                if (it in 0..1440) true else false
            } ?: false
        }

        val testPref = findPreference<Preference>("test_reply")
        testPref?.setOnPreferenceClickListener {
            val testReply = PersonaEngine.generateReply("测试消息", "test")
            XposedBridge.log("NukeAutoReply: Test reply = $testReply")
            requireContext().toast("测试回复: $testReply")
            true
        }
    }

    private fun Context.toast(msg: String) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show()
    }
}