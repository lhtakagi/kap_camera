# 咔谱咔立得 · Kap Camera

[![Android CI](https://github.com/lhtakagi/kap_camera/actions/workflows/android.yml/badge.svg)](https://github.com/lhtakagi/kap_camera/actions/workflows/android.yml) [![v1.0.0](https://img.shields.io/badge/release-v1.0.0-176c65)](https://github.com/lhtakagi/kap_camera/releases/tag/v1.0.0) [![APK downloads](https://img.shields.io/github/downloads/lhtakagi/kap_camera/v1.0.0/kap_camera-1.0.apk?label=APK%20downloads)](https://github.com/lhtakagi/kap_camera/releases/tag/v1.0.0)

给照片加上时间、地点和一句备注。拍摄前就能看到水印效果，长按拖动即可避开画面主体。适合旅行记录、日常随拍和项目照片整理。

**[下载 v1.0.0 测试版 APK](https://github.com/lhtakagi/kap_camera/releases/download/v1.0.0/kap_camera-1.0.apk)** · [English](README.en.md) · [反馈问题](https://github.com/lhtakagi/kap_camera/issues/new/choose) · [更新记录](CHANGELOG.md) · [架构与计划](CONTRIBUTING.md)

**Android 8.0+**　|　**Kotlin · CameraX · Jetpack Compose**　|　无需注册，无广告

## 拍摄前可以做什么

| 功能 | 选项 |
| --- | --- |
| 时间 | 跟随系统、自定义起点后递增、固定时刻 |
| 地址 | 自动定位、手动输入、地点搜索、地图选点、收藏和历史记录 |
| 水印 | 经典打卡、简约透明、工程记录、大字时间，可调字号、颜色、透明度和位置 |
| 相机 | 前后镜头、点按对焦、双指变焦、闪光灯、倒计时、三种比例与画质 |
| 保存 | 水印照片写入系统相册，可同时保留无水印原片 |

> 下载时请选择 Release 附件中的 APK。首版采用调试签名，已完成编译和四项单元测试，尚未完成真机兼容性测试。

## 使用

1. 安装 APK，首次打开允许相机权限。自动地址需要位置权限，Android 8、9 保存照片还需存储权限。拒绝位置权限后，可在设置开启自定义地址或关闭地址显示。
2. 轻触预览对焦，双指缩放，长按水印拖动，轻触水印或右上角设置进入设置页。点击顶部比例或闪光按钮循环切换。闪光效果取决于镜头硬件。
3. 选择系统时间、自定义递增或固定时间。点日期、时分和秒分别调整。递增模式从设定时刻开始，按设备时钟经过的时间计算，退出后仍继续。改动手机时钟也会影响递增结果。
4. 开启自定义地址后，可输入文字、搜索地点、选择地图中心点或复用最近地址。搜索结果也会设置选点地图中心。没有定位或搜索结果时地图初始中心为北京。收藏操作立即生效。其余设置点保存生效。
5. 点击白色快门拍摄。相册按钮打开最近一张照片。系统相册中打开 Pictures/Kapu 可查看全部照片。可选另存无水印原片。精细、标准、省空间分别限制成片最长边为 4096、2560、1600 像素，实际分辨率受设备和比例影响。
6. 恢复系统时间与自动定位后，点击保存。首版仅拍照。

## 数据说明

- 成片上时间和地址使用相同的排版。水印可编辑，不能独立证明实际拍摄时间或地点。程序不改动系统时钟、系统定位或其他应用。
- 成片根据原图方向校正，复制原图可用的拍摄日期、设备型号、曝光等部分 EXIF 字段。自定义文字不会写入 EXIF 时间或 GPS 字段。需要留存完整拍摄文件请打开另存无水印原片。
- 地址、历史和收藏保存在应用私有目录。关闭自动地址可停止本应用请求位置。系统定位及 Geocoder 服务可能通过网络查询坐标和地名。地图使用 osmdroid 与 OpenStreetMap 在线瓦片，会请求选中区域的地图数据。应用不上传照片。
- 部分手机缺少系统地理编码服务或网络不可用，可能只显示坐标，搜索无结果或地图空白。可在设置中直接输入地址。地图数据 © OpenStreetMap contributors，https://www.openstreetmap.org/copyright 。

## 构建与测试

用 Android Studio 打开本目录，使用 JDK 17、SDK Platform 35、Build Tools 35.0.0。Gradle Wrapper 8.10.2，Android Gradle Plugin 8.8.2，Kotlin 2.0.21。首次构建需连接 Google Maven、Maven Central 和 Gradle 分发站。

Windows 运行 `gradlew.bat :app:assembleDebug :app:testDebugUnitTest`。APK 在 app/build/outputs/apk/debug/。源码包不含签名密钥，其他环境构建的调试包签名可能不同。

建议实机测试横竖屏、前后镜头、拖动后成片位置、离线手填、拒绝定位权限、相册保存与原片对照。




## 自动检查

[Android CI](https://github.com/lhtakagi/kap_camera/actions/workflows/android.yml) 在代码或构建配置变更及拉取请求中运行单元测试、构建调试包。临时产物保留 7 天，签名可能与发布版不同。日常安装请使用上方的 Release 链接。
