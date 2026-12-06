# 无名小服 · 社区 Android 客户端

无名小服（zszzz.xyz）社区的第三方 Android 客户端。原生界面，直连站点 REST 接口，支持聊天室、论坛、公告、消息通知与账号体系。

> 深空玻璃 · Dark Glass 主题 · 跟随站点配色

## 功能

| 模块 | 说明 |
| --- | --- |
| 聊天室 | 实时轮询（3s）、访客可发言、发言额度显示、断线可点重试 |
| 论坛 | 分类筛选、分页、帖子详情、回复、点赞、发帖 |
| 公告 | 服务器公告列表，可展开全文；服务器状态卡片（依赖站点 status 接口） |
| 消息 | 未读角标、全部已读、点击跳转对应帖子 |
| 我的 | 登录/注册（站内网页完成 VAPTCHA 人机验证）、资料修改、我的帖子、退出登录 |
| 账号 | 会话 Cookie 本地持久化 + 用户信息缓存，冷启动不需要重新登录 |

## 技术特点

- **零第三方依赖**：只使用 Android SDK 原生组件，无 AndroidX、无 Retrofit/OkHttp，APK 约 100 KB
- **自管 Cookie 层**：自己拼 `Cookie` 头、自己解析 `Set-Cookie`，不依赖 `java.net.CookieManager`
  的隐式行为（它对无 Domain 属性的会话 Cookie 的处理会导致会话丢失）
- **CSRF 自适应**：站点 token 在 `config.csrf` 里且按会话轮换，请求失败自动重取重试
- **离线容错**：用户信息缓存到本地，网络抖动时不会把"拿不到"当成"已登出"
- **防重复提交**：提交类按钮带禁用态 + 冷却，避免连点发两条
- **加载进度条**：所有页面共用的顶部进度条，快速涨到 99%，数据到位后跑满淡出

## 目录结构

```
.
├── AndroidManifest.xml
├── assets/captcha.html      # 本地 VAPTCHA 验证页（可选链路）
├── res/                     # 深色主题、矢量图标、自适应图标
├── src/com/tykevin/zszzz/community/
│   ├── MainActivity.java    # 外壳 + 底部导航 + 进度条
│   ├── ChatPage.java        # 聊天室
│   ├── ForumPage.java       # 论坛
│   ├── NewsPage.java        # 公告 + 服务器状态
│   ├── NotifyPage.java      # 消息通知
│   ├── MePage.java          # 我的 / 资料
│   ├── AuthWebActivity.java # 网页登录（含 VAPTCHA）
│   ├── CaptchaActivity.java # 本地 VAPTCHA 验证（可选）
│   ├── Net.java             # 网络层：Cookie / CSRF / 重试 / 日志
│   ├── Ui.java              # 玻璃组件、进度条、防连点
│   └── Page.java
└── build.sh                 # 一键构建脚本（aapt + javac + d8 + apksigner）
```

## 构建

本项目不需要 Android Studio，也**不需要电脑**：脚本走 `aapt → javac → d8 → apksigner` 裸工具链，可在 Termux 里直接编译。

依赖：

- JDK 17+（Termux: `pkg install openjdk-17`）
- `aapt`（Termux: `pkg install aapt`）
- `android.jar`（API 34/36 平台包）
- `r8.jar`（含 D8）

```bash
# 准备自己的签名密钥（不要用别人的）
keytool -genkeypair -keystore dsh.keystore -storetype PKCS12 -alias dshkey \
  -keyalg RSA -keysize 2048 -validity 10000 -storepass 你的密码 -keypass 你的密码 \
  -dname "CN=Your Name"

# 编译
./build.sh
```

`build.sh` 里的路径按你的工具位置修改即可。

## 已知限制

- 站点的 `api/system/status.php` 目前返回 502，服务器状态卡片会显示"暂不可用"
- 登录依赖站点网页完成 VAPTCHA 人机验证，原生直连登录会被服务端拒绝
- 头像目前使用首字母色块，尚未加载站点真实头像
- 帖子正文的 Markdown 以纯文本显示

## 免责声明

本项目为个人开发的第三方客户端，与 Mojang Studios / Microsoft 无关，与站点运营方无隶属关系。站点 API 可能随服务端更新而变化。

## License

MIT

## 发布版本

| 版本 | 说明 |
| --- | --- |
| beta0.2.4 (261206) | 首个公开版本：聊天室 / 论坛 / 公告 / 消息 / 我的，深空玻璃主题 |

APK 见 [Releases](../../releases)。

## 相关链接

- 站点：https://zszzz.xyz
- 社区：https://zszzz.xyz/#/community
