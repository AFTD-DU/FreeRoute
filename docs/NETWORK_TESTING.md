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
