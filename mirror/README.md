# FreeRoute 国内索引镜像

此目录用于部署到 Tencent EdgeOne Pages，提供轻量 JSON 索引和更新清单。

- 构建命令：留空（纯静态文件）
- 输出目录：`mirror`
- 入口：`index.html`
- API：`index.json`、`manifest.json`

**只托管元数据，不上传 APK 二进制文件。** EdgeOne 免费版适合静态网页与索引；其官方免费版使用说明明确排除游戏安装包等大型文件分发，因此 FreeRoute 不会把 APK 放在此免费 CDN 上。

部署后还需将 EdgeOne 分配的公开 URL 写入 Android 客户端配置，并从中国大陆网络实测。当前没有部署 URL，不能将此目录标记为线上可用。
