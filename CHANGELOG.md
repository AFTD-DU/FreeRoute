# 更新日志

## [0.2.2] - 2026-12-31

### Added
- 新增离线 APK 索引 JSON 导出，通过 Android 系统保存位置选择器写出元数据备份。
- 导出文件包含格式标识、Schema 版本、生成时间、应用名、包名、版本、文件大小、SHA-256、签名摘要和状态。
- 明确写入 `containsApkFiles=false`：索引备份不包含 APK 二进制文件，不能单独用于恢复 APK。
- 版本号升级至 0.2.2（versionCode 5）。

### Validation
- GitHub Actions Debug 构建成功，APK 已生成并通过 ZIP 完整性检查。
- 尚未完成真机导出与 JSON 文件解析验收。

## [0.2.1] - 2026-12-31

### Added
- 本地 APK 卡片新增“导出”，通过 Android 系统文件保存选择器将应用私有目录中的 APK 副本复制到用户指定位置。
- 本地 APK 卡片新增“删除”，二次确认后删除应用私有目录副本并同步清理元数据；不影响用户最初选择的原始文件。
- 版本号升级至 0.2.1（versionCode 4）。

### Validation
- GitHub Actions Debug 构建成功，APK 已生成并通过 ZIP 完整性检查。
- 尚未完成 Android 真机导出、删除和重启后数据持久化测试。

## [0.2.0] - 2026-12-31

### Added
- 新增本地 APK 导入：通过 Android 系统文件选择器选择 APK，并复制到应用私有目录。
- 解析 APK 应用名称、包名、版本名和版本号。
- 计算 APK 文件 SHA-256，并读取签名证书 SHA-256 摘要。
- 将本地 APK 元数据保存在设备上，支持离线查看。
- 搜索框扩展为同时检索本地 APK 名称、包名、版本和 VPN 服务。

### Security notes
- 导入文件默认标记为“来源可信度未验证”；计算摘要不等于验证文件安全。
- 签名摘要目前只记录，尚未与可信基准比较；未实现自动安装。

### Validation
- GitHub Actions Debug 构建成功（源码提交：`a4dac9a`）；已生成 0.2.0 Debug APK。尚未完成真机安装和本地 APK 导入测试。

## [0.1.1] - 2026-12-31

### Added
- 产品定位扩展为全球多渠道 Android 应用资源目录，不再局限于 VPN。
- 增加 Google Play、APKPure、APKMirror、Uptodown、F-Droid、GitHub Releases 来源入口。
- 增加第三方 APK 来源风险提示。
- 增加机器可读来源清单 `catalog/sources.json`，记录来源类型、信任策略和默认网络状态。
- 将中国大陆网络直连兼容性列为 P0 验收要求。
- 新增需求、来源策略和网络测试文档。

### Validation
- GitHub Actions Debug APK 构建成功（构建源码提交：`d9b0b8a`）。已生成 Debug APK 构建产物；尚未完成真机安装测试。

### Not yet implemented
- 应用级版本聚合、APK 下载、哈希/签名校验、离线包导入导出。
- 国内备用镜像部署和移动/联通/电信/Wi-Fi 实测。
- 真机安装/导入测试与正式 APK 发布。

## [0.1.0] - 2026-12-31
- 创建 Android 原生项目骨架、VPN 候选目录、搜索收藏和中英文切换。
