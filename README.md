# 智慧职教助手 Android

Android 版目标工程，面向 Android 8.0+，当前构建 ABI 为 arm64-v8a（适配 iQOO Z9 Turbo / Android 15）。

## 当前移植内容

- 已接入 Chaquopy Python 3.12 运行时。
- 已将上游 `11273/mooc-work-answer` 的核心 Python 包移入 `app/src/main/python`：`AIMoocMain`、`ZYKMoocMain`、`base`、`MoocMain`、`NewMoocMain`。
- Android bridge 已连接原项目的 MOOC / AI 优课 API 客户端和资源库 API 客户端。
- 当前界面提供账号登录、课程读取、跳过关键词、正常/快速学习管理入口。
- MOOC / AI 优课媒体计时已改为每轮随机 10–50 秒；计时使用单调时钟，学习记录仍通过原项目的服务端回读逻辑确认。
- 资源库沿用原项目的资源元数据和记录处理器。

## 构建

GitHub Actions 会在 push 到 main 后执行：

```bash
gradle :app:assembleDebug
```

产物路径：`app/build/outputs/apk/debug/app-debug.apk`。

## 说明

当前版本是移植中的 Android 版本，不应将“成功编译”理解为所有原项目菜单均已移植。题目导出、OAuth 浏览器登录、后台任务生命周期和真机平台联调仍需继续完成与验证。不要在公开 issue 或日志中提交账号密码、OAuth token、Cookie 或个人身份信息。

上游源码：https://github.com/11273/mooc-work-answer
