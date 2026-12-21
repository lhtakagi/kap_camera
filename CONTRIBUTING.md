# 开发与反馈 · Contributing

[中文说明](README.md) · [English build instructions](README.en.md#build)

## 代码导览 · Code map

| 文件 | 调试入口 |
| --- | --- |
| MainActivity.kt | 相机预览、权限与拍摄交互 |
| Settings.kt | 拍摄选项与设置界面 |
| Map.kt | 地点搜索与地图选点 |
| Stamp.kt | 水印样式与绘制 |
| Photo.kt | 成片处理和相册保存 |
| TimeTest.kt | 系统时间、固定时间、跨年递增与设置恢复 |

## 实机复现

用虚构地址拍摄一张无个人信息的测试照片。切换横竖屏和前后镜头，比较预览和成片的水印位置。拒绝定位后手填地址，再检查相册中的成片与原片。

## 后续计划 · Proposed work

- [ ] 建立设备兼容性表，记录 Android 版本、镜头和相册保存结果。
- [ ] 增加旋转、裁切与水印边界测试。
- [ ] 检查断网和拒绝定位时的手动地址流程。

Test both camera directions and compare the preview with the saved image. Use a fictional address and strip location metadata before sharing.

## 提交修改 · Pull requests

每次聚焦一个问题，附复现步骤、修改前后的表现和已运行的测试。请勿提交签名密钥、个人设置、真实定位、账号信息或未脱敏截图。

Keep each patch focused. Include reproduction steps, expected behavior and test results. Keep credentials and personal data out of reports and commits.
