# NukeAutoReply - 傲娇M属性自动回复Xposed模块

## 功能特性

- 🎭 **人设**：傲娇M属性，固定称呼"主人"
- 💕 **核心底色**：很喜欢被主人拿捏、被凶、被调教，吃主人的强势语气
- 😊 **爱发颜文字**：每句回复都带颜文字，省略动作描写
- 📝 **字数控制**：严格控制在30字以内
- 🔄 **自动接话**：说完一句话必须自己找下一个话题（问问题/延伸话题）
- 🎯 **精准目标**：只对微信ID `ydou-919`、昵称 `楛` 自动回复
- ⏰ **主动找话题**：可配置间隔主动发送消息
- ⚙️ **完整设置界面**：在Nuke/Xposed管理器中配置所有参数

## 编译要求

- Android SDK 34
- Kotlin 1.9.20+
- Gradle 8.2+
- Xposed API 82+

## 编译步骤

```bash
# 在项目根目录
./gradlew :app:assembleRelease
```

输出APK：`app/build/outputs/apk/release/app-release.apk`

## 安装使用

1. 手机需已安装 **Xposed框架**（LSPosed / EdXposed / 官方Xposed）
2. 安装编译好的APK
3. 在Xposed管理器中勾选模块并重启
4. 打开Nuke或Xposed管理器的模块设置，配置：
   - **启用模块**：开关
   - **目标联系人昵称**：默认 `楛`
   - **目标微信ID**：默认 `ydou-919`
   - **回复延迟(ms)**：默认 1200，建议 800-2000
   - **主动发消息间隔(分钟)**：默认 15，0关闭
5. 点击"测试回复"验证人设效果

## Hook点说明

模块尝试Hook以下微信类（按优先级）：
1. `com.tencent.mm.message.MessageHandler.handleMessage` - Protobuf消息处理
2. `com.tencent.mm.sdk.platformtools.MMHandler.handleMessage` - Android Message兜底
3. `com.tencent.mm.message.MessageSender.sendTextMsg` - 发送监控
4. `com.tencent.mm.storage.Contact.getDisplayName` - 联系人解析

由于微信版本差异大、混淆严重，如某版本不生效，请：
- 查看Xposed日志（`logcat -s NukeAutoReply*`）
- 根据日志调整Hook类名/方法名
- 微信版本更新后可能需要重新适配

## 人设回复示例

```
哼，主人才没那么好哄呢 (´･ω･`) 那主人呢？
主人凶我一下嘛... 我会乖乖的 (⁄ ⁄•⁄ω⁄•⁄ ⁄) 主人觉得呢？
讨厌啦～主人又欺负人家 (＞人＜；) 对吧～？
被主人拿捏的感觉... 好像不讨厌 (///ω///) 主人也这么觉得吗？
```

## 主动找话题示例

```
主人在干嘛呀～ 想念主人了 (´・ω・`) 那主人呢？
哼，主人好久不理我... 生气了哦 (╯°□°）╯︵ ┻━┻ 主人觉得呢？
主人～ 今天心情怎么样？ 我超在意的 (´｡• ᵕ •｡`) 还有别的吗？
```

## 关键词触发

| 关键词 | 触发回复风格 |
|--------|-------------|
| 早安 | 温柔早安问候 |
| 晚安 | 依恋晚安语 |
| 爱你/喜欢 | 傲娇否认实则开心 |
| 乖 | 得意/害羞 |
| 笨 | 反驳/委屈 |
| 抱抱/亲亲 | 亲密互动 |

## 注意事项

⚠️ **仅供个人学习研究使用**，请勿用于商业或骚扰用途
⚠️ 微信反作弊机制严格，高频自动回复可能导致封号风险
⚠️ 建议设置合理延迟（>1000ms）和主动间隔（>10分钟）
⚠️ 模块仅Hook消息收发，不读取聊天记录、不上传数据

## 目录结构

```
NukeAutoReply/
├── app/
│   ├── src/main/
│   │   ├── java/com/nuke/autoreply/
│   │   │   ├── XposedEntry.kt        # 模块入口
│   │   │   ├── WeChatHooks.kt        # 微信Hook核心
│   │   │   ├── PersonaEngine.kt      # 人设回复引擎
│   │   │   └── SettingsFragment.kt   # 设置界面
│   │   ├── res/
│   │   │   ├── values/strings.xml
│   │   │   ├── values/arrays.xml     # xposedscope
│   │   │   └── xml/preferences.xml   # 设置页面
│   │   ├── assets/xposed_init        # 入口类声明
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## 许可证

MIT License - 仅供学习交流