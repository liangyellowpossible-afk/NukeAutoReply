package com.nuke.autoreply

import android.content.SharedPreferences
import android.preference.PreferenceManager
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage

class XposedEntry : IXposedHookLoadPackage {

    companion object {
        const val TAG = "NukeAutoReply"
    }

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "com.tencent.mm") return

        XposedBridge.log("$TAG: Loading module for WeChat")
        
        val prefs = PreferenceManager.getDefaultSharedPreferences(lpparam.classLoader)
        
        try {
            WeChatHooks.hookAll(lpparam.classLoader, prefs)
            XposedBridge.log("$TAG: All hooks installed successfully")
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: Hook installation failed: ${e.message}")
            XposedBridge.log(e)
        }
    }
}