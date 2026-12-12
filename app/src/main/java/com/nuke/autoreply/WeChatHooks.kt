package com.nuke.autoreply

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.util.Log
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.lang.reflect.Method
import java.util.concurrent.ConcurrentHashMap

object WeChatHooks {

    const val TAG = "NukeAutoReply-WeChat"
    private val scope = CoroutineScope(Dispatchers.IO + Job())
    private val handler = Handler(Looper.getMainLooper())
    private val messageCache = ConcurrentHashMap<String, Long>()
    private var activeJob: Job? = null

    @JvmStatic
    fun hookAll(classLoader: ClassLoader, prefs: SharedPreferences) {
        XposedBridge.log("$TAG: Starting WeChat hooks")
        
        try {
            hookMsgReceiver(classLoader, prefs)
            XposedBridge.log("$TAG: MsgReceiver hooked")
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: MsgReceiver hook failed: ${e.message}")
        }

        try {
            hookMsgSender(classLoader, prefs)
            XposedBridge.log("$TAG: MsgSender hooked")
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: MsgSender hook failed: ${e.message}")
        }

        try {
            hookContactGetter(classLoader)
            XposedBridge.log("$TAG: ContactGetter hooked")
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: ContactGetter hook failed: ${e.message}")
        }

        startActiveScheduler(classLoader, prefs)
    }

    private fun hookMsgReceiver(classLoader: ClassLoader, prefs: SharedPreferences) {
        try {
            val clazz = classLoader.loadClass("com.tencent.mm.message.MessageHandler")
            XposedHelpers.findAndHookMethod(clazz, "handleMessage", 
                "com.tencent.mm.protocal.protobuf.Message", object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val protoMsg = param.args[0]
                    if (protoMsg == null) return
                    
                    scope.launch {
                        processProtoMessage(protoMsg, classLoader, prefs)
                    }
                }
            })
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: Proto hook failed, trying fallback: ${e.message}")
            hookMsgReceiverFallback(classLoader, prefs)
        }
    }

    private fun hookMsgReceiverFallback(classLoader: ClassLoader, prefs: SharedPreferences) {
        try {
            val clazz = classLoader.loadClass("com.tencent.mm.sdk.platformtools.MMHandler")
            XposedHelpers.findAndHookMethod(clazz, "handleMessage", android.os.Message::class.java, object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val msg = param.args[0] as? android.os.Message ?: return
                    scope.launch {
                        processAndroidMessage(msg, classLoader, prefs)
                    }
                }
            })
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: Fallback hook failed: ${e.message}")
        }
    }

    private fun processProtoMessage(protoMsg: Any, classLoader: ClassLoader, prefs: SharedPreferences) {
        try {
            val content = extractContent(protoMsg)
            val sender = extractSender(protoMsg)
            val msgId = extractMsgId(protoMsg)
            
            if (content.isNullOrBlank() || sender.isNullOrBlank()) return
            
            val now = System.currentTimeMillis()
            val lastTime = messageCache.getOrDefault(msgId, 0L)
            if (now - lastTime < 2000) return
            messageCache[msgId] = now

            if (!isTarget(sender, prefs)) return

            XposedBridge.log("$TAG: [IN] $sender: $content")

            val reply = PersonaEngine.generateReply(content, sender)
            if (reply.isNotBlank()) {
                val delay = prefs.getInt("reply_delay", 1200).toLong()
                handler.postDelayed({
                    sendTextMessage(sender, reply, classLoader)
                }, delay)
            }
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: Process proto error: ${e.message}")
        }
    }

    private fun processAndroidMessage(msg: android.os.Message, classLoader: ClassLoader, prefs: SharedPreferences) {
        try {
            val obj = msg.obj ?: return
            val content = tryGetField(obj, "content") as? String ?: obj.toString()
            val sender = tryGetField(obj, "talker") as? String 
                ?: tryGetField(obj, "fromUser") as? String
                ?: tryGetField(obj, "sender") as? String
            
            if (sender.isNullOrBlank()) return
            if (!isTarget(sender, prefs)) return

            XposedBridge.log("$TAG: [IN-Android] $sender: $content")

            val reply = PersonaEngine.generateReply(content, sender)
            if (reply.isNotBlank()) {
                val delay = prefs.getInt("reply_delay", 1200).toLong()
                handler.postDelayed({
                    sendTextMessage(sender, reply, classLoader)
                }, delay)
            }
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: Process android msg error: ${e.message}")
        }
    }

    private fun extractContent(obj: Any): String? {
        return tryGetField(obj, "content") as? String
            ?: tryGetField(obj, "msgContent") as? String
            ?: tryGetField(obj, "strContent") as? String
            ?: tryGetField(obj, "mContent") as? String
    }

    private fun extractSender(obj: Any): String? {
        return tryGetField(obj, "talker") as? String
            ?: tryGetField(obj, "fromUser") as? String
            ?: tryGetField(obj, "sender") as? String
            ?: tryGetField(obj, "mTalker") as? String
    }

    private fun extractMsgId(obj: Any): String {
        return (tryGetField(obj, "msgId") as? String
            ?: tryGetField(obj, "msgSvrId") as? String
            ?: tryGetField(obj, "mMsgId") as? String
            ?: obj.hashCode().toString())
    }

    private fun tryGetField(obj: Any, fieldName: String): Any? {
        try {
            val field = XposedHelpers.findField(obj.javaClass, fieldName)
            return XposedHelpers.getObjectField(obj, field)
        } catch (e: Throwable) {
            return null
        }
    }

    private fun isTarget(sender: String, prefs: SharedPreferences): Boolean {
        // 支持多个目标微信ID，用逗号分隔
        val targetWxids = prefs.getString("target_wxids", "ydou-919,x_kii9") ?: "ydou-919,x_kii9"
        val targetNames = prefs.getString("target_names", "楛") ?: "楛"
        
        val wxidList = targetWxids.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val nameList = targetNames.split(",").map { it.trim() }.filter { it.isNotBlank() }
        
        val matchWxid = wxidList.any { sender == it }
        val matchName = nameList.any { sender.contains(it, ignoreCase = true) }
        
        return matchWxid || matchName
    }

    private fun hookMsgSender(classLoader: ClassLoader, prefs: SharedPreferences) {
        try {
            val clazz = classLoader.loadClass("com.tencent.mm.message.MessageSender")
            XposedHelpers.findAndHookMethod(clazz, "sendTextMsg", 
                String::class.java, String::class.java, object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    val toUser = param.args[0] as? String
                    val content = param.args[1] as? String
                    if (toUser != null && content != null) {
                        XposedBridge.log("$TAG: [OUT] $toUser: $content")
                    }
                }
            })
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: Sender hook failed: ${e.message}")
        }
    }

    private fun hookContactGetter(classLoader: ClassLoader) {
        try {
            val clazz = classLoader.loadClass("com.tencent.mm.storage.Contact")
            XposedHelpers.findAndHookMethod(clazz, "getDisplayName", object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val name = param.result as? String
                    if (name == "楛") {
                        XposedBridge.log("$TAG: Target contact [楛] resolved")
                    }
                }
            })
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: Contact hook failed: ${e.message}")
        }
    }

    fun sendTextMessage(toUser: String, content: String, classLoader: ClassLoader) {
        scope.launch {
            try {
                val senderClass = classLoader.loadClass("com.tencent.mm.message.MessageSender")
                val method = senderClass.getDeclaredMethod("sendTextMsg", String::class.java, String::class.java)
                method.isAccessible = true
                method.invoke(null, toUser, content)
                XposedBridge.log("$TAG: [SENT] $toUser: $content")
            } catch (e: Throwable) {
                XposedBridge.log("$TAG: Send failed: ${e.message}")
                tryAlternativeSend(toUser, content, classLoader)
            }
        }
    }

    private fun tryAlternativeSend(toUser: String, content: String, classLoader: ClassLoader) {
        try {
            val msgMgrClass = classLoader.loadClass("com.tencent.mm.message.MessageManager")
            val method = msgMgrClass.getDeclaredMethod("sendMessage", String::class.java, String::class.java, Int::class.java)
            method.isAccessible = true
            method.invoke(null, toUser, content, 1)
            XposedBridge.log("$TAG: [SENT-alt] $toUser: $content")
        } catch (e: Throwable) {
            XposedBridge.log("$TAG: Alt send failed: ${e.message}")
        }
    }

    private fun startActiveScheduler(classLoader: ClassLoader, prefs: SharedPreferences) {
        val interval = prefs.getInt("active_interval", 15)
        if (interval <= 0) return

        // 获取第一个目标微信ID用于主动发消息
        val targetWxids = prefs.getString("target_wxids", "ydou-919,x_kii9") ?: "ydou-919,x_kii9"
        val firstTarget = targetWxids.split(",").firstOrNull()?.trim() ?: "ydou-919"

        activeJob = scope.launch {
            while (true) {
                try {
                    delay(interval * 60 * 1000L)
                    val topic = PersonaEngine.generateActiveTopic()
                    if (topic.isNotBlank()) {
                        val delay = prefs.getInt("reply_delay", 1200).toLong()
                        handler.postDelayed({
                            sendTextMessage(firstTarget, topic, classLoader)
                        }, delay)
                        XposedBridge.log("$TAG: [ACTIVE] $topic -> $firstTarget")
                    }
                } catch (e: Throwable) {
                    XposedBridge.log("$TAG: Active scheduler error: ${e.message}")
                }
            }
        }
    }

    fun stopActiveScheduler() {
        activeJob?.cancel()
        activeJob = null
    }
}