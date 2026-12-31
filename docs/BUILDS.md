# 构建记录

## 0.2.5 Debug（构建验证中）

- 版本号：0.2.5（versionCode 8）
- 变更：APK 元数据索引 JSON 导入/恢复；校验索引结构和字段；区分真实本地 APK 与仅索引记录，保护已有真实文件。
- 功能代码提交：`eca57cc98e1014df0d8f39a49e1e0676bf08190c`；版本号提交：`b28ac8e8fb05e8e38c3753d9eaf2ddfea965d3d3`；身份键修复：`7326aaab63c1cb1d54225fddebc600895b34c33b`。
- 构建时源码 HEAD：`7326aaab63c1cb1d54225fddebc600895b34c33b`。
- 工作流运行：[52936077821](https://github.com/AFTD-DU/FreeRoute/actions/runs/52936077821)，Assemble debug APK 与 Upload debug APK 均成功。
- Artifact ID：`18318525245`（临时 CI 产物，保留至 2027-03-31）。
- APK 大小：16,437,863 bytes；SHA-256：`667f0e8e10bd0ca877f3ae14e7c5337dda319b1631b1ebf404e4629c8dba37c5`。
- 验证：Artifact ZIP 与 APK ZIP 完整性检查通过；包类型为 Debug，不是正式 Release 签名。
- 真机安装/索引往返测试与中国大陆网络实测：未完成。

## 0.2.4 Debug

- 版本号：0.2.4（versionCode 7）
- 变更：APK 导入时记录来源声明、导入时间和备注；索引 JSON 同步导出这些元数据。
- 构建源码提交：`1571e5536f6cbc56bb394f07a267ab47956f768a`（APK 来源/时间/备注功能）；构建时仓库 HEAD：`c8001958740f7ca291dcaf95c64cbeb2c870a377`。
- 工作流运行：[52934398111](https://github.com/AFTD-DU/FreeRoute/actions/runs/52934398111)。
- 构建结果：Assemble debug APK 与 Upload debug APK 均成功。
- Artifact ID：`18316263054`。
- APK 大小：16,437,867 bytes。
- SHA-256：`831e624739483f16dee624e391ebb320953081792b84e252b0dfa94e0e4f9fd0`。
- 包类型：Debug（调试签名），不是正式 Release 签名。
- 验证：Artifact ZIP 与 APK ZIP 完整性检查通过。
- 真机安装、中国大陆网络和下载镜像：尚未验证。

## 0.2.3 Debug

- 版本号：0.2.3（versionCode 6）
- 变更：增加当前网络下 GitHub Releases、GitHub raw、jsDelivr、Gitee HTTPS 连通性探测；只发起小型请求，不下载 APK。
- 构建源码提交：`0ecf4975ebaded7877974699fb207b5c0c0d4c90`
- 工作流运行：[52933241675](https://github.com/AFTD-DU/FreeRoute/actions/runs/52933241675)
- 构建结果：成功；Assemble debug APK 与 Upload debug APK 均成功。
- Artifact ID：`18316418432`（保留至 2027-03-31，属于临时 CI 产物）
- APK：`app-debug.apk`
- 文件大小：16,437,856 bytes
- SHA-256：`e4e75800fd82c4fa8c91872065a559895e11dc194e99ed5322bf707ab30e7f0c`
- 包类型：Debug（调试签名），不是正式 Release 签名
- 验证：Artifact ZIP 与 APK ZIP 完整性检查通过
- 尚未验证：真实 Android 设备安装、诊断 UI 真机体验、中国大陆运营商网络和实际 APK 下载。
- 发布状态：尚未创建 `v0.2.3` 标签；GitHub Releases 当前为空。

注意：SHA-256 用于确认文件与此构建产物一致，不代表 APK 本身经过安全审计。CI Artifact 有过期时间，不应视为长期下载镜像。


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
