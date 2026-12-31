## 0.2.3 Debug（构建验证中）

- 版本号：0.2.3（versionCode 6）
- 变更：增加当前网络下 GitHub Releases、GitHub raw、jsDelivr、Gitee HTTPS 连通性探测。
- 构建源码提交：待 CI 确认。
- 工作流运行：待 CI 确认。
- APK / SHA-256：构建成功后补录。
- 中国大陆网络：未实测。
- 诊断功能只做小型 HTTPS 请求，不代表 APK 文件下载成功。

# 构建记录

## 0.2.0 Debug

- 构建方式：GitHub Actions / Android CI
- 源码提交：`a4dac9a515f5fd308b1f8dd3da78ec9d8994fd90`
- 工作流运行：[52922085670](https://github.com/AFTD-DU/FreeRoute/actions/runs/52922085670)
- 构建结果：成功
- APK：`app-debug.apk`
- 文件大小：16,405,036 bytes
- SHA-256：`03d4bc65a70c524bc0489da809a77ffef9d8af03301d923b2ee35af5c3ef4e44`
- 包类型：Debug（调试签名），不是正式 Release 签名
- 验证：APK ZIP 完整性检查通过
- 尚未验证：真实 Android 设备安装、文件选择器导入体验、签名摘要在多种 APK 上的解析表现

注意：SHA-256 用于确认下载文件与此构建产物一致，不代表 APK 本身经过安全审计。


## 0.2.1 Debug

- 版本号：0.2.1（versionCode 4）
- 变更：本地 APK 导出与删除管理
- 构建源码提交：`194eb3612fab5ca65d5f857935efd0a54c5ad051`
- 工作流运行：[52930774837](https://github.com/AFTD-DU/FreeRoute/actions/runs/52930774837)
- 构建结果：成功
- Artifact ID：`18315391996`
- APK：`app-debug.apk`
- 文件大小：16,421,418 bytes
- SHA-256：`d390c2e2d5d38954768dce4d6b2a0284389d2d4f86685ac59905d1fc6e0520b6`
- 包类型：Debug（调试签名），不是正式 Release 签名
- 验证：APK ZIP 完整性检查通过
- 尚未验证：真实 Android 设备安装、APK 导出、删除、重启后数据持久化

注意：SHA-256 用于确认下载文件与此构建产物一致，不代表 APK 本身经过安全审计。


## 0.2.2 Debug

- 版本号：0.2.2（versionCode 5）
- 变更：本地 APK 元数据索引 JSON 导出（不包含 APK 文件）
- 功能代码提交：`17f5456bff8d19a02f8f7bb41a30ae29711a1947`
- 工作流运行：[52931400020](https://github.com/AFTD-DU/FreeRoute/actions/runs/52931400020)
- 构建结果：成功（APK assemble 与 artifact upload 步骤均成功）
- Artifact ID：`18315279216`
- APK：`app-debug.apk`
- 文件大小：16,421,413 bytes
- SHA-256：`45631b4381cb0a11e068744ab1782c738aeb03c1ba1247f376e036e89b164600`
- 包类型：Debug（调试签名），不是正式 Release 签名
- 验证：Artifact ZIP 与 APK ZIP 完整性检查通过
- 尚未验证：真实 Android 设备安装、索引导出与 JSON 文件内容在目标设备上的体验

注意：索引文件只包含元数据，不包含 APK 二进制文件；SHA-256 不代表 APK 经过安全审计。
