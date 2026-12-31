# 网络可达性测试规范

每条测试记录至少包含：
- `tested_at`：ISO 8601 时间（含时区）
- `network_type`：China Mobile / China Unicom / China Telecom / Home Wi-Fi / Overseas / Other
- `target_type`：homepage / download / update_api / index
- `target_url`：实际测试 URL
- `result`：untested / reachable / unreachable / needs_verification / stale
- `http_status`、DNS 结果、耗时和错误信息（可用时）
- `app_version` 与 Android 版本

DNS 解析成功不代表 HTTPS 可用；页面打开不代表文件完整；下载成功不代表签名可信。VPN 服务网站可达不代表 VPN 隧道可连接。未经实际测试不得标记 reachable。当前项目没有中国大陆网络实测数据。

## 0.2.3 客户端诊断能力

客户端可对以下端点发起小型 HTTPS Range 请求并记录 HTTP 状态码与耗时：
- GitHub Releases 页面：`https://github.com/AFTD-DU/FreeRoute/releases/latest`
- GitHub raw 文件：`https://raw.githubusercontent.com/AFTD-DU/FreeRoute/main/README.md`
- jsDelivr CDN 文件：`https://cdn.jsdelivr.net/gh/AFTD-DU/FreeRoute@main/README.md`
- Gitee 首页：`https://gitee.com/`

HTTP 4xx 也可能表示 TLS/HTTP 服务已到达，但请求路径或资源不存在；不能把 4xx 直接解释为 APK 下载成功。当前探测不测量 APK 文件下载，不测更新 API，也不验证签名。用户应在不同运营商 SIM 卡和 Wi-Fi 下分别运行并记录结果。

## 国内 APK 分发状态

- GitHub Releases：预定为正式发布入口，尚未完成 0.2.3 Release 发布。
- GitHub Actions Artifact：用于临时构建验收，受保留期限限制，不作为长期下载入口。
- jsDelivr：仅用于可公开访问的源码/索引文件，不承载 APK 二进制分发。
- Gitee：已加入连通性探测，但尚未建立仓库镜像或 Release 镜像，不能视为已可下载。
- 中国大陆可用性：全部未实测。
