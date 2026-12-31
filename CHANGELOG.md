# 更新日志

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
- CI 构建、真机测试与正式 APK 发布。

## [0.1.0] - 2026-12-31
- 创建 Android 原生项目骨架、VPN 候选目录、搜索收藏和中英文切换。
