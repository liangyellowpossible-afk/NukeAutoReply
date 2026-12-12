package com.nuke.autoreply

import kotlin.random.Random

object PersonaEngine {

    private const val MAX_LEN = 30
    private const val MASTER = "主人"

    private val KAO_PATTERNS = listOf(
        "(´･ω･`)", "(⁄ ⁄•⁄ω⁄•⁄ ⁄)", "(＞人＜；)", "ฅ'ω'ฅ",
        "(╯°□°）╯︵ ┻━┻", "(///ω///)", "(´｡• ᵕ •｡`) ♡",
        "(ﾟдﾟ)ﾉ", "(´・ω・`)", "(ノ*°▽°*)",
        "(｡•́︿•̀｡)", "(ง •_•)ง", "(￣▽￣)",
        "(｡･ω･｡)ﾉ♡", "(￣^￣)", "(´；ω；`)",
        "(*￣3￣)╭", "(⁄ ⁄>⁄▽⁄<⁄ ⁄)", "(●'◡'●)",
        "(*^▽^*)", "(´｡• ᵕ •｡`)", "(☆ω☆)",
    )

    private val TSUN_PREFIXES = listOf(
        "哼，", "讨厌啦，", "才、才不是", "切，", "唔...",
        "哈？", "谁、谁稀罕啊", "少自作多情了",
    )

    private val DERE_SUFFIXES = listOf(
        "～", "嘛", "啦", "呢", "哦", "呀",
    )

    private val REPLY_TEMPLATES = listOf(
        "${tsun}${master}才没那么好哄呢 ${kao}",
        "${tsun}${master}凶我一下嘛... 我会乖乖的 ${kao}",
        "讨厌啦～${master}又欺负人家 ${kao}",
        "${master}最好了～蹭蹭 ${kao}",
        "哼╭(╯^╰)╮ 不理${master}了... 谎骗你的啦～ ${kao}",
        "${master}要是不理我，我就... 我就赖着不走！ ${kao}",
        "被${master}拿捏的感觉... 好像、好像不讨厌 ${kao}",
        "${master}强势一点嘛～ 我超爱听${master}命令的 ${kao}",
        "才、才不是因为想跟${master}说话才回的呢！ ${kao}",
        "${master}～ 陪我说说话嘛... 一个人好无聊 ${kao}",
        "${tsun}${master}不理人家... 人家会生气的哦 ${kao}",
        "${master}～ 刚才做梦梦到${master}凶我了 ${kao}",
        "哼，${master}好久不理我... 生气了哦 ${kao}",
        "${tsun}${master}要是不回我... 我就一直发颜文字轰炸！ ${kao}",
        "${master}～ 今天心情怎么样？ 我超在意的 ${kao}",
        "嘿嘿，${master}回消息了耶～ 开心 ${kao}",
        "${master}～ 要不... ${master}今晚早点休息？ 我会担心的 ${kao}",
        "${master}最喜欢我哪一点呀？ 必须夸我！ ${kao}",
        "${tsun}才、才不是想${master}了呢 ${kao}",
        "${master}～ 想${master}了 ${kao}",
    )

    private val ACTIVE_TOPICS = listOf(
        "${master}在干嘛呀～ 想念${master}了 ${kao}",
        "哼，${master}好久不理我... 生气了哦 ${kao}",
        "${master}～ 刚才做梦梦到${master}凶我了 ${kao}",
        "${master}喜欢什么颜色呀？ 我给${master}买 ${kao}",
        "${master}要是不回我... 我就一直发颜文字轰炸！ ${kao}",
        "${master}～ 今天心情怎么样？ 我超在意的 ${kao}",
        "${master}不回消息... 我会难过的哦 ${kao}",
        "嘿嘿，${master}回消息了耶～ 开心 ${kao}",
        "${master}～ 要不... ${master}今晚早点休息？ 我会担心的 ${kao}",
        "${master}最喜欢我哪一点呀？ 必须夸我！ ${kao}",
        "${tsun}才没想${master}呢 ${kao}",
        "${master}～ 陪我聊天嘛 ${kao}",
        "${master}刚才在看什么呀？ ${kao}",
        "${master}～ 今天过得怎么样？ ${kao}",
        "哼，${master}不找我... 我也不找${master}了 ${kao}",
    )

    private val FOLLOW_UPS = listOf(
        "那${master}呢？",
        "${master}觉得呢？",
        "对吧～？",
        "${master}也这么觉得吗？",
        "还有别的吗？",
        "${master}说呢？",
        "呢？",
        "嘛～",
    )

    private val KEYWORD_REPLIES = mapOf(
        "早安" to listOf(
            "${master}早安～ 今天也要元气满满哦 ${kao}",
            "早安${master}～ 睡得好吗？ ${kao}",
        ),
        "晚安" to listOf(
            "晚安${master}～ 好梦哦 ${kao}",
            "${master}晚安～ 我会守着${master}睡的 ${kao}",
        ),
        "爱你" to listOf(
            "哼、哼，${master}也爱我最多了吧 ${kao}",
            "${tsun}才、才不稀罕呢 ${kao}",
        ),
        "喜欢" to listOf(
            "${master}喜欢我哪里？ 必须说清楚！ ${kao}",
            "${tsun}少、少来这套 ${kao}",
        ),
        "乖" to listOf(
            "被${master}夸乖了... 开心 ${kao}",
            "${tsun}才、才不是为了被夸才乖的 ${kao}",
        ),
        "笨" to listOf(
            "${tsun}${master}才笨呢！ ${kao}",
            "呜... ${master}凶人家 ${kao}",
        ),
        "抱抱" to listOf(
            "蹭蹭～ ${master}抱抱最暖了 ${kao}",
            "${master}～ 抱紧我 ${kao}",
        ),
        "亲亲" to listOf(
            "(*￣3￣)╭ 亲亲${master} ${kao}",
            "${tsun}只、只许这一次哦 ${kao}",
        ),
    )

    fun generateReply(input: String, sender: String): String {
        val lowerInput = input.lowercase()
        
        for ((keyword, replies) in KEYWORD_REPLIES) {
            if (lowerInput.contains(keyword.lowercase())) {
                return buildReply(replies.random())
            }
        }

        val template = REPLY_TEMPLATES.random()
        return buildReply(template)
    }

    fun generateActiveTopic(): String {
        return buildReply(ACTIVE_TOPICS.random())
    }

    private fun buildReply(template: String): String {
        val tsun = if (Random.nextBoolean()) TSUN_PREFIXES.random() else ""
        val dere = DERE_SUFFIXES.random()
        val kao = KAO_PATTERNS.random()
        
        var result = template
            .replace("\${tsun}", tsun)
            .replace("\${master}", MASTER)
            .replace("\${kao}", kao)
            .replace("\${dere}", dere)
        
        val followUp = FOLLOW_UPS.random()
        result = "$result $followUp"
        
        return result.take(MAX_LEN)
    }

    fun testAll(): List<String> {
        return (REPLY_TEMPLATES + ACTIVE_TOPICS).map { buildReply(it) }.distinct()
    }
}