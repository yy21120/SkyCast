# SkyCast（逐光）

SkyCast 是一款面向风光、天文与强天气摄影场景的 AI 气象决策助手。它不只展示天气，而是回答：值不值得出发、何时拍摄、去哪里拍、风险是否可接受，以及判断依据是什么。

## 下载 Android v0.2.3

1. 从 [v0.2.3 发布页](https://github.com/yy21120/SkyCast/releases/tag/v0.2.3) 下载 `SkyCast-v0.2.3.apk`。需要 Android 8.0（API 26）或更新版本。
2. 在手机上打开 APK。若系统要求授权，允许当前浏览器或文件管理器安装应用，再按提示完成安装。
3. 打开 SkyCast 查看武汉晚霞概览、拍摄建议和候选机位。实时预报和在线对话需要互联网及可用的 SkyCast 服务。服务连接失败时，应用会显示带标记的缓存或演示数据。

APK 自带运行所需的客户端组件，可脱离电脑和 USB 使用。通过 [签名与构建说明](android/README.md#安装包与源码构建) 查看包名、升级条件和开发依赖。

## 当前阶段

项目进入 `M2 — 晚霞摄影 Agent MVP`：

- 产品全链路和指标已经定义；
- 4 周 MVP 的范围与验收标准已经定义；
- Android、后端和 C++ 核心模块的边界已经定义；
- C++ 核心模块已建立第一组领域模型与测试；
- FastAPI 后端已建立武汉晚霞回放与实时 Provider 边界；
- Android 已支持机会卡、可追溯详情、离线缓存和实况结果反馈；
- 服务端已支持 SQLite 反馈持久化和客户端幂等重试；
- 数据源准入目录已覆盖天气预报、官方预警、雷达和 FY-4 卫星候选来源；
- 武汉强对流合成事件包和可替换 RadarProvider 已建立；
- Android 首页已集成晚霞概览、武汉拍摄地图和对话式摄影建议；
- 服务端已提供有事实边界的 Agent 接口，并支持 DeepSeek 与确定性降级回复；
- 首次安装在无服务、无缓存时仍可进入明确标注的离线演示模式；
- Git 仓库采用 GitHub Flow 和 Conventional Commits。

## 文档入口

- [产品全链路总纲](docs/PRODUCT_BLUEPRINT.md)
- [MVP PRD](docs/PRD_MVP.md)
- [晚霞摄影 Agent MVP PRD v2.0](docs/SkyCast_晚霞摄影Agent_MVP_PRD_v2.0.docx)
- [技术架构](docs/ARCHITECTURE.md)
- [数据源准入与公开演示边界](docs/DATA_SOURCE_ADMISSION.md)
- [武汉合成雷达回放契约](docs/RADAR_REPLAY_CONTRACT.md)
- [Git 实战工作流](docs/GIT_WORKFLOW.md)
- [产品待办](docs/BACKLOG.md)

## 仓库结构

```text
SkyCast/
├─ docs/                 产品、架构、迭代与 Git 文档
├─ core/                 可复用 C++20 领域与计算核心
├─ android/              Android Compose 客户端
├─ server/               FastAPI 数据接入与评估服务
├─ data/catalog/         机器可读的数据源准入目录
├─ data/sample/wuhan/    可公开回放的武汉样例
├─ tools/                文档生成与准入校验工具
└─ .github/              Issue 与 Pull Request 模板
```

## 当前可运行内容

```powershell
cmake -S core -B build/core -G Ninja
cmake --build build/core
ctest --test-dir build/core --output-on-failure
```

武汉晚霞 API 和反馈服务的运行方式见 [server/README.md](server/README.md)，客户端运行与质量门禁见 [android/README.md](android/README.md)。

## 产品原则

1. 官方预警与 AI 研判严格分层。
2. 每个结论都展示来源、观测时间、有效期、置信度和模型版本。
3. LLM 负责解释，不替代数值模型作出气象结论。
4. 安全约束优先于景观评分和路线效率。
5. 每个版本必须有可重复的测试和量化验收结果。
