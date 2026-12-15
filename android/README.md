# SkyCast Android

Android MVP 首页使用晚霞橙紫渐变视觉，展示简洁天气/晚霞概览和对话式摄影 Agent。详细数据与地图会根据问题逐步出现，避免首屏信息过载。

首页只保留晚霞主卡和 Agent 对话框。通过“未来三天怎么样”“几点出发”“帮我规划拍摄地图”等问题，才在对话下方按需展开趋势、详细天气或地图模块，并自动滚动到新结果。询问地点或导航后展示武汉候选机位地图；配置高德 Android Key 后自动启用可缩放地图，x86 模拟器保留可选机位预览。Agent 返回失败时，客户端会依据当前结构化评估生成离线建议，不会把语言模型当作概率计算器。

主卡的日轨迹会按武汉时区每分钟更新太阳位置，晚霞染色窗口用高亮色段和色点表示。发出第一条问题后，主卡折叠为日轨迹条；Agent 使用固定高度的内部滚动区，最新消息优先进入视野，历史对话可滑动回看。地图、趋势和详情卡只在当前问题明确相关时出现，不跨问题累积；“今天值得去吗”等判断问题仅回复文字。对话首次到达滚动边界时只停留阅读，第二次继续同方向滑动才触发主卡与 Agent 的线性联动切换；首次尚未对话时，也可连续下滑主卡展开 Agent。

DeepSeek 服务端部署、高德 Key、SHA1 和导航接入步骤见 `docs/MVP_API_AND_MAP_SETUP.md`。

点击任意机会卡可进入详情页，查看：

- 染色开始、日落和染色结束时刻（统一转换为武汉时区）；
- 完整评分因子、观测值、单位、贡献和解释；
- 未校准规则基线值、概率状态、置信度和模型版本；
- 数据来源、采样时间、获取时间和可用的公开来源链接；
- 当前数据来自在线请求、离线缓存还是过期缓存。

`baseline_probability` 在客户端固定标注为“未校准规则基线值”，仅用于规则排序，不能解释为晚霞发生的真实概率。来源按钮只接受合法的 `http` 或 `https` 地址。

## 实况结果反馈

详情页底部提供“记录实况”入口。用户可以选择明显晚霞、普通晚霞或未出现，填写 1～5 级拍摄质量，并添加最多 200 字的可选备注。

- 每次反馈使用随机 `client_feedback_id`，网络失败后的原样重试复用同一请求；
- 失败时保留选择、质量和备注，用户修改内容后会生成新的幂等键；
- 提交中禁止重复点击，成功后展示明确确认状态；
- 客户端不主动采集姓名、手机号、精确位置或设备唯一标识；
- 页面提醒用户不要在备注中填写个人敏感信息。

反馈当前需要在线提交。离线反馈队列、账号体系、图片上传和公开评论不属于此版本。

## 安装包与源码构建

[v0.2.3 发布页](https://github.com/yy21120/SkyCast/releases/tag/v0.2.3) 提供原始调试签名 APK。应用包名为 `com.yy21120.skycast`，版本号为 `0.2.3`，内部版本号为 `5`。覆盖安装要求原有应用使用相同签名，且原有内部版本号不高于 `5`。

普通用户只需 Android 8.0 或更新版本和 APK。在线功能需要能访问 APK 内置的 [SkyCast 服务](https://skycast-api-bqf1.onrender.com/ready)。高德原生地图在支持的 ARM 设备上运行，x86 模拟器使用本地机位预览。

从源码构建需要以下环境。

- 安装支持 Android Gradle Plugin 9.3 的 Android Studio，优先使用其自带的 JDK。命令行构建至少需要 JDK 17。通过 SDK Manager 或 `sdkmanager` 安装 SDK 37 平台、Android SDK Build Tools 36.0.0 和 Platform Tools（用于 `adb`）。
- 使用仓库自带的 Gradle Wrapper 9.5。首次构建需要联网下载 Gradle 和 Maven 依赖。
- 调试构建访问自建 API 时，传入 `SKYCAST_API_BASE_URL`。发布构建使用 `SKYCAST_RELEASE_API_BASE_URL` 配置 HTTPS 服务。启用高德原生地图时，提供与包名和签名 SHA1 绑定的 `AMAP_API_KEY`。
- 自建后端需要 Python 3.12 或更新版本，FastAPI 等依赖随 `server/pyproject.toml` 安装。启用 DeepSeek 时，在服务端配置对应凭据。参见 [后端说明](../server/README.md) 和 [API 与地图接入](../docs/MVP_API_AND_MAP_SETUP.md)。

## 模拟器联调

Android 模拟器通过专用宿主机地址访问电脑上的 API：

```text
http://10.0.2.2:8000
```

先在仓库根目录启动服务：

```powershell
cd server
.\.venv\Scripts\python.exe -m uvicorn app.main:app --reload
```

可以在仓库根目录一次完成服务启动、模拟器构建、安装和启动：

```powershell
.\tools\run_android_mvp.ps1
```

脚本默认只选择 Android 模拟器，不依赖 USB 端口转发。x86/x86_64 模拟器使用可点击的本地武汉机位预览；高德 10.x 原生地图仅在 ARM 设备上加载。

### 构建可脱离 USB 使用的 APK

手机不连接 USB 和电脑时，APK 必须访问长期在线的 HTTPS 服务。`127.0.0.1`、`10.0.2.2`、`adb reverse`、局域网 IP 和临时 Cloudflare 域名都不是可发布配置。先部署 `server` 并验证健康检查，再构建：

```powershell
cd android
.\gradlew.bat --% assembleDebug -PSKYCAST_API_BASE_URL=https://你的正式服务域名
```

生成文件位于 `android/app/build/outputs/apk/debug/app-debug.apk`。将它复制到手机后直接安装，运行时不需要 USB，但手机需要可用的互联网连接。正式发布前应改用 release 签名构建。

当前页面明确标注“规则评分基线·非官方天气预报”。Release 构建不会允许明文 HTTP，正式部署时必须替换为 HTTPS API。

Windows 下建议通过 `subst S: <仓库绝对路径>` 映射纯英文盘符，再从 `S:\android` 构建。项目已允许中文工程路径，但 Gradle/JUnit 的测试类路径仍可能受非 ASCII 路径影响。

## 离线缓存

客户端使用 Room 保存武汉晚霞最近一次成功响应：

- 在线请求成功后先写入 `opportunity_cache`，再展示在线状态；
- 请求失败且存在缓存时继续展示机会卡，并标记“离线缓存”；
- 缓存超过 6 小时后标记“缓存已过期，仅供参考”；
- 缓存页面可通过“重新获取”主动恢复在线数据；
- 从缓存进入详情页时继续保留离线或过期状态及“重新获取”入口；
- 损坏或无法解析的缓存会被删除，不会导致 App 崩溃。
- 首次安装且网络不可用时，展示明确标注的内置演示数据；该数据不能误认为当前天气。

缓存表首版以 `城市:场景:天数` 为键保存 JSON 快照和本地缓存时间。Room Schema 保存在 `app/schemas`，数据库升级时必须提交新的 Schema 和迁移测试。

## Android 质量门禁

从纯英文映射路径执行：

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
.\gradlew.bat connectedDebugAndroidTest
```

第二条命令需要已启动的 Android 模拟器或已连接设备，用于运行真实 Room 数据库、机会卡导航、详情页和反馈表单 Compose 测试。
