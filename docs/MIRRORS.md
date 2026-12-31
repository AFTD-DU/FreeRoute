# 国内镜像与分发架构

## 目标

让 FreeRoute 的索引、来源目录、更新清单和校验文件在中国大陆有独立于 GitHub 的备用访问入口。镜像仅改善 FreeRoute 文件分发，不代表 VPN 隧道可用。

## 免费方案选择

### Tencent EdgeOne Pages Free：索引与清单首选

- 官方提供长期免费的 Pages 用量套餐，支持连接 Git 仓库、静态站点部署；实际额度和账户资格以控制台为准。
- 本仓库已准备 `mirror/` 静态目录，含 `index.html`、`index.json`、`manifest.json`。
- README 提供一键部署入口，输出目录填写 `mirror`，纯静态项目无需构建命令。
- **限制：EdgeOne 免费版说明排除游戏安装包等大型文件分发**，所以 FreeRoute 只将它用于 JSON 索引/清单，不将 APK 放到该免费 CDN。
- 真实上线还需维护者登录 EdgeOne 并授权 GitHub 仓库；平台 URL 生成前状态为“待部署”。

### APK 大文件分发

**Gitee Release 附件是当前最有希望的零成本 APK 镜像候选**：Gitee 官方帮助允许发行版附加文件，单附件不超过 100 MB、仓库附件总量不超过 1 GB（推荐项目等配额可能更高）。FreeRoute 0.2.5 APK 约 16.4 MB，满足单文件大小限制；但必须由项目维护者创建/授权 Gitee 仓库并上传，且需确认账户额度、匿名下载和大陆网络真实下载。Gitee 官方发行版附件说明：[创建 Release](https://help.gitee.com/repository/release/create)。这不是 Gitee Pages，附件托管与 Pages 下线是两回事。

### 不再采用的方案

- Gitee Pages：Gitee 官方反馈确认 Pages 功能已下架，不作为新项目部署方案。
- GitHub Pages/jsDelivr：保留为海外或备用入口，不承诺大陆可用。

## 分层设计

| 层 | 内容 | 优先级 | 说明 |
|---|---|---:|---|
| 目录镜像 | JSON 索引、来源目录、版本清单 | P0 | EdgeOne Pages Free |
| 校验镜像 | SHA-256 清单、签名元数据 | P0 | 与文件分开发布 |
| 更新入口 | latest/version manifest | P1 | 只返回版本和下载地址 |
| APK 镜像 | 获授权的 APK 文件 | P1 | 需独立确认合规托管服务 |
| 应用本体 | FreeRoute APK | P1 | 正式 Release 后再分发 |

## 客户端回退规则

- 对每个资源分别记录 primary URL、mirror URLs、来源、版本、文件大小、SHA-256、签名证书摘要和更新时间。
- 下载前显示来源与目标地址；下载后先校验 SHA-256。
- 主地址失败时按配置顺序尝试备用地址；记录 HTTP 状态、耗时、实际下载字节数和校验结果。
- 镜像内容与可信来源 SHA-256 不一致时，立即标记校验失败。
- 镜像未完成大陆移动/联通/电信/宽带实测前，状态只能是“未测试”。

## 当前状态（2026-12-31）

- 已准备 EdgeOne Pages 静态镜像目录：`mirror/`。
- README 已加入一键部署入口；仍需用户登录 EdgeOne 并授权 GitHub，平台 URL 尚未生成。
- `mirror/index.json` 当前明确标记 staging、APK 未发布、无 APK 下载地址。
- Gitee Pages 已下架；Gitee Release 附件已列为 APK 免费镜像候选，但尚未获得仓库写入授权/上传 APK。
- 尚未从中国大陆移动、联通、电信及家庭宽带完成真实下载测试。
- 当前不宣称国内镜像已上线或大陆下载可用。

## 安全与合规

- 只镜像项目自有文件或已获得明确再分发授权的 APK。
- 不复制来源不明的 APK，不镜像私有/受限内容。
- 不托管代理节点、账号密码或用户凭据。
- 公开下载必须同时公开版本、来源、SHA-256 和签名摘要；签名证书轮换需有明确记录。
