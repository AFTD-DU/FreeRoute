# FreeRoute 通行证

**FreeRoute** 是全球 Android 应用发现、APK 来源聚合与离线资源管理工具。VPN 只是应用类别之一。项目不绑定单一应用商店，支持多渠道发现和用户自有 APK 备份。

> 当前版本：0.2.5 · APK 索引导入/恢复与真实文件分离 · GitHub Actions Debug 构建成功；国内镜像部署准备完成，待账户授权

## 核心原则

- **多渠道**：Google Play、APKPure、APKMirror、Uptodown、F-Droid、GitHub Releases、开发者官网、用户本地导入。
- **中国大陆网络直连（P0）**：应用、索引、更新服务、离线资源包尽可能可由大陆网络直连；按移动/联通/电信/Wi-Fi 分别实测。
- **全球资源**：同时面向中国大陆与全球网络环境。
- **离线优先**：已保存的资源、元数据、校验信息和安装说明断网可查看。
- **可验证**：记录包名、版本、来源、时间、SHA-256、签名证书摘要和核验状态。
- **诚实标注**：第三方平台不等于开发者官方；网页可访问不代表 APK 下载成功；VPN 官网可访问不代表隧道可连接。

## 当前实现（0.2.5）

- [x] Kotlin + Jetpack Compose 工程骨架（最低 Android 6.0 / API 23）
- [x] 中文 / 英文界面切换（主要界面文案）
- [x] VPN 候选目录、搜索与本地收藏
- [x] 多渠道来源入口：Google Play、APKPure、APKMirror、Uptodown、F-Droid、GitHub
- [x] 第三方来源风险提示
- [x] 机器可读来源清单：`catalog/sources.json`
- [x] 中国大陆可用性标记为“未实测”
- [x] 从系统文件选择器导入本地 APK，并复制到应用私有目录
- [x] 计算 APK 文件 SHA-256，解析包名、版本、应用名称
- [x] 读取 APK 签名证书 SHA-256（仅记录，不代表信任已验证）
- [x] 本地 APK 元数据持久化，断网可查看
- [x] APK 导入时记录用户声明的来源渠道、导入时间和可选备注（均未验证）
- [x] 本地 APK 删除（确认后删除应用私有副本并同步元数据）
- [x] 通过 Android 系统保存位置导出 APK 副本
- [x] 导出离线 APK 索引 JSON（元数据备份，不包含 APK 二进制文件）
- [x] 导入/恢复元数据索引，校验格式、Schema、记录数、字段长度和 SHA-256 格式
- [x] 明确区分真实本地 APK 与仅索引记录；索引不能伪造本地文件，不能覆盖已有真实文件
- [x] 仅索引记录禁用 APK 导出；删除操作只删除索引记录
- [ ] 应用级多渠道搜索和版本聚合
- [ ] 在线 APK 下载、可信摘要比对和签名基准验证
- [ ] 离线资源包导入 / 导出
- [x] 当前网络下载通道 HTTPS 连通性探测（GitHub Releases / raw / jsDelivr / Gitee；仅设备侧小型请求，不下载 APK）
- [ ] 大陆运营商网络可达性测试记录
- [ ] 国内可信备用下载和镜像配置
- [ ] 在线索引更新、过期资源告警
- [x] GitHub Actions Debug 构建验证（0.1.1、0.2.0、0.2.1、0.2.2、0.2.3 已通过）；版本标签可自动发布 Debug 预发布 APK（0.2.3 尚未打标签，当前无 Release）
- [ ] 真机测试和正式 Release

## APK 来源策略

| 来源 | 定位 | 默认策略 |
|---|---|---|
| Google Play | 官方应用商店 | 优先核对开发者与包名 |
| 开发者官网 | 官方分发 | 核对 HTTPS 域名和官方签名 |
| GitHub Releases | 开发者发布 | 核对仓库归属、Release、校验文件 |
| F-Droid | 开源应用仓库 | 核对仓库签名、构建来源 |
| APKPure / APKMirror / Uptodown | 第三方平台 | 仅作发现/备用；逐包核验 |
| 用户本地导入 | 用户自有文件 | 默认待核验 |

来源列表不是安全背书。SHA-256 只有在摘要来自可信渠道时才有验证意义。

## 中国大陆网络兼容性（P0）

0.2.3 新增设备侧下载通道诊断；0.2.4 为本地 APK 记录增加来源声明、导入时间和备注，可在当前网络下探测 GitHub Releases、GitHub raw、jsDelivr 和 Gitee 的 HTTPS 响应状态与耗时。该功能不下载 APK、不验证文件完整性，也不代表中国大陆已通过测试。

分发策略与下载入口状态见 [下载与镜像策略](docs/DOWNLOADS.md)；国内镜像分层、候选托管和上线前置条件见 [国内镜像架构](docs/MIRRORS.md)。

国内镜像已准备 EdgeOne Pages 静态索引站（`mirror/`），尚未实际部署：需要维护者登录腾讯 EdgeOne 并授权 GitHub 仓库。Gitee Pages 已下架，不再作为部署方案。EdgeOne 免费版仅用于索引/清单，不托管 APK 二进制；APK 大文件优先评估 Gitee Release 附件（官方支持发行版附件，单附件上限 100 MB、仓库附件总量 1 GB；具体账户和项目配额仍以平台页面为准），EdgeOne 免费 CDN 不承载 APK。

- 应用本体、索引、更新检查优先选择大陆可直连的部署方式。
- 官网、下载文件、更新 API 分开测试。
- 测试记录包含时间、网络类型、目标、结果和错误。
- 国内备用下载仅使用合法授权、可追溯且可校验的渠道；目前尚未部署国内镜像。
- 未实测不得标记“可访问”，更不能将网站可达冒充 VPN 可用。

## 安全与隐私

不收集账号密码，不托管来源不明的代理节点，不静默安装 APK。下载后应核验哈希并尽可能比对可信签名证书。当前版本支持本地 APK 导入和摘要计算，但尚未实现可信签名基准比对、在线下载或自动安装。

详见 [需求](docs/REQUIREMENTS.md)、[安全说明](docs/SECURITY.md)、[网络测试规范](docs/NETWORK_TESTING.md)、[来源清单](docs/SOURCES.md) 和 [构建记录](docs/BUILDS.md)。

## 构建

- JDK 17
- Android SDK 35
- Android Gradle Plugin 8.7.3
- Gradle 8.9

```bash
gradle :app:assembleDebug
```

预期 APK：`app/build/outputs/apk/debug/app-debug.apk`。只有 GitHub Actions 成功后才标记 CI 构建通过。

## 版本状态

| 版本 | 状态 | 内容 |
|---|---|---|
| 0.1.0 | 源码原型 | VPN 目录、搜索、收藏、多语言框架 |
| 0.1.1 | 多渠道目录 MVP | 多平台 APK 来源入口和风险说明；CI Debug 构建已通过 |
| 0.2.0 | 本地 APK 资源库 MVP | 本地 APK 导入、包信息解析、SHA-256 和签名摘要记录；CI 已通过，未完成真机验收 |
| 0.2.1 | 本地 APK 管理增强 | 新增 APK 导出与删除；CI Debug 构建成功，真机验收待完成 |
| 0.2.2 | 离线索引备份 | 新增本地 APK 元数据 JSON 导出；CI Debug 构建成功，真机验收待完成 |
| 0.2.3 | 下载通道诊断 | 新增 GitHub Releases/raw、jsDelivr、Gitee HTTPS 探测；CI Debug 构建成功，Artifact 可下载，尚无正式 Release、真机和大陆网络验收 |
| 0.2.4 | APK 来源元数据 | 新增来源声明、导入时间和备注记录；CI Debug 构建成功，真机安装与中国大陆网络实测待完成 |
| 0.2.5 | 索引恢复 | 新增元数据索引导入/恢复、输入校验和真实 APK/索引记录区分；CI Debug 构建成功，真机验收待完成 |

每次代码更新同步维护 README、CHANGELOG、路线图、来源清单和版本号。功能状态以代码、CI 和测试证据为准。
