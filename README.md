# 智慧职教 Android 助手

Android 原生客户端工程，目标设备：Android 15 / arm64-v8a（iQOO Z9 Turbo）。

## 当前工程状态
- Android 原生应用骨架：Kotlin + Jetpack Compose。
- 目标平台：常规 MOOC / AI 优课、资源库。
- 计时模块独立实现，支持可配置的 10–50 秒随机调度策略。
- 原项目参考： https://github.com/11273/mooc-work-answer

## 构建
推送到 GitHub 后，Actions 使用 Android SDK 构建 debug APK。此工程当前仍处于移植阶段；平台登录/API 适配必须逐项完成并验证后才能标记为可用。

## 设备参数
- minSdk 26
- compileSdk / targetSdk 35
- ABI: arm64-v8a
