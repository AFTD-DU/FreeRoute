# 更新日志

## 国内镜像部署准备（不改变 APK 版本号）

- 新增 `mirror/` 静态目录：索引、更新清单和简易状态页，为 EdgeOne Pages 免费托管准备部署内容。
- README 增加 EdgeOne Pages 一键部署入口，待维护者登录并授权 GitHub 后才能生成线上地址。
- 明确 EdgeOne 免费版只用于静态元数据，不承载 APK 安装包；APK 镜像另行评估 Gitee Release 附件。
- Gitee Pages 已下架，停止将其列为 Pages 部署选项。
- 当前镜像仍未上线，尚无大陆网络实测数据。

# 更新日志

## 0.2.5

- 新增 APK 索引 JSON 导入/恢复；仅接受 `freeroute-apk-index` Schema 1 元数据清单，不将索引误当作 APK 文件包。
- 导入前校验格式、Schema 版本、最多 1000 条记录、文件大小/字段长度、包名格式及 SHA-256/签名摘要格式。
- 新增 `filePresent` 状态，明确区分本地真实 APK 与仅索引记录；旧记录默认按真实文件兼容读取。
- 索引记录不生成虚假文件路径、不覆盖已有真实 APK；仅索引记录禁用 APK 导出，删除时只移除索引元数据。
- 版本号：0.2.5；versionCode：8。GitHub Actions Debug 构建成功（run `52936077821`，Artifact ID `18318525245`）；APK 大小 16,437,863 bytes，SHA-256 `667f0e8e10bd0ca877f3ae14e7c5337dda319b1631b1ebf404e4629c8dba37c5`；Artifact ZIP 与 APK ZIP 完整性检查通过。尚未完成真机安装及索引导入/导出往返测试。

## 0.2.4（镜像架构文档补充）

- 新增 docs/MIRRORS.md，明确国内索引、校验文件、更新入口、APK 镜像和应用本体的分层策略。
- 明确先部署小型索引/校验镜像，再评估 APK 大文件托管；主备地址均需 SHA-256 校验。
- 明确 Gitee 仓库/对象存储尚未获得写入授权或部署，当前没有可宣称上线的国内镜像。
- 此次仅更新架构与文档，不改变 APK 版本号和构建产物。

## 0.2.4

- APK 导入前增加来源声明选择：本地导入、Google Play、APKPure、APKMirror、Uptodown、F-Droid、开发者官网、GitHub Releases、其他。
- 记录 APK 导入时间与可选备注。
- 来源明确标注为用户声明、未验证；不把来源选择等同于签名可信验证。
- APK 索引 JSON 和本地持久化记录同步包含来源、导入时间、备注。
- 版本号：0.2.4；versionCode：7。
- GitHub Actions Debug 构建成功（run `52934398111`，Artifact ID `18316263054`）；APK 大小 16,437,867 bytes，SHA-256 `831e624739483f16dee624e391ebb320953081792b84e252b0dfa94e0e4f9fd0`；Artifact ZIP 与 APK ZIP 完整性检查通过。
- 尚未完成真机安装和中国大陆运营商网络实测。

## [0.2.3] - 2026-12-31

### Added
- 新增下载通道 HTTPS 连通性诊断，探测 GitHub Releases、GitHub raw、jsDelivr 和 Gitee 的响应状态及耗时。
- 诊断结果按当前设备和当前网络实时生成，不预置中国大陆可用结论。
- 明确区分网站/索引 HTTPS 连通性、APK 完整下载和 VPN 隧道连通性。
- 增加 Android INTERNET 普通权限；探测仅发送小型 Range 请求，不下载完整 APK。
- 版本号升级至 0.2.3（versionCode 6）。

### Validation
- GitHub Actions Debug 构建成功（run `52933241675`；源码提交 `0ecf4975ebaded7877974699fb207b5c0c0d4c90`；Artifact ID `18316418432`）。APK 文件大小 16,437,856 bytes，SHA-256 `e4e75800fd82c4fa8c91872065a559895e11dc194e99ed5322bf707ab30e7f0c`；Artifact ZIP 与 APK ZIP 完整性检查通过。
- 尚无中国大陆移动/联通/电信/Wi-Fi 实测记录；0.2.3 尚未创建 v0.2.3 标签，因此没有 GitHub Release。未完成真机安装测试。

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
