简体中文 · [English](README.en.md)

# HandleOnly · 手势条开关 v0.5.2 试用版

HandleOnly 可以在保留手势导航的同时隐藏或恢复屏幕底部的小白条。隐藏只改变指示条颜色，底部留白需通过独立的实验性高度功能调整。

## 试用范围与实测情况

**作者仅在索尼 Xperia 1 IV 国行版（XQ-CT72，Android 14，固件 64.2.F.2.233）上做过真机测试。** 已确认正常使用的是 v0.5.1。**v0.5.2 尚未经过真机验证。**

本版取消了机型与固件版本检查，其他手机也可以试用。仍要求 **Android 14（API 34）、机主用户 0、可通过 `su` 使用 Root**，临时 Root 也可以。各厂商的导航资源、默认颜色和高度可能不同，操作可能被拒绝，也可能出现导航异常或恢复失败。

> **从 v0.5.1 换到试用版时请注意**，两版签名不同，无法覆盖安装。请在旧版中先点「恢复默认高度」和「恢复显示」，确认生效后再卸载旧版、安装新版。

建议先在另一台设备上保存下方恢复命令。首次使用先查询状态，再测试隐藏和恢复小白条，最后再考虑试用高度功能。导航异常或读数不符合预期时请停止试用。恢复命令中的 `XQCT72` 是沿用的覆盖名称，其他手机也请原样使用。

**[下载 v0.5.2 APK](https://github.com/liangtju/HandleOnly/raw/refs/heads/main/downloads/HandleOnly_v0.5.2.apk)** · [版本说明和源码](https://github.com/liangtju/HandleOnly/releases/tag/v0.5.2) · [SHA-256 校验值](checks/SHA256SUMS)

> **卸载前**请先恢复默认高度和小白条显示。卸载应用不会自动撤销系统覆盖。

## 权限说明

本应用不会获取或安装 Root，不自动启动，不需要 Termux。没有声明联网、存储、无障碍或悬浮窗权限。Root 授权本身权限很大，请先核对应用和来源。应用不会在打开时请求 Root。点按功能按钮后通过 su 调用应用内置脚本，查询状态也需要授权。

## 历史记录 · v0.5.1 启动修复（仅适用于旧版）

保留 v0.5.0 包名和签名，版本号从 5 递增到 6，可直接覆盖安装。无需先卸载、撤销已有覆盖或重启手机。

旧版在 setContentView 之前调用 Window.getInsetsController，Android 14 的 PhoneWindow 会在窗口视图尚未初始化时访问空对象。新版移除这段调用，由日间和夜间主题提供系统栏配色。颜色、导航和实验性高度操作逻辑未变。

在 Robolectric 4.14.1 的 Android 14 环境中，使用对应 APK 的资源与各版 Java 源码，运行 tests/LaunchTest.java。旧版日间、夜间、横屏三项均在 MainActivity 第 102 行抛出 NullPointerException。新版三项均通过，涵盖首次加载、切页、暂停后恢复和界面重建。原始日志见 checks/launch-*.log。新版测试环境记录了 Invalid ID 0x00000000 提示，未抛出异常或造成用例失败。这些测试不调用 Root，也未连接实体手机。

## 首次使用

1. 安装签名 APK，打开「手势条开关」，先点「查询状态」。在 ReSukiSU 中单独授权此应用。包名为 cn.handleonly.xperia。
2. 如已用 v0.2 或 v0.3 隐藏，应用沿用既有两项颜色覆盖。无须重置，也请勿同时运行旧版脚本。
3. 在「小白条」页点隐藏或恢复。自动刷新通过系统覆盖管理服务短暂切为三键，再恢复原手势。操作期间不要锁屏、切换导航方式或强行停止应用。若提示手动刷新，在系统设置中搜索“系统导航”，切到三键后再切回手势。也可以关闭自动刷新，手动切换导航方式。
4. 在「底栏高度」页先点查询状态。高度功能要求手势模式下默认横屏和竖屏高度均为 24 dp。滑块提供 0 至 23 dp，步长 1 dp。建议从 16 dp 开始，点「试用 20 秒」。核对本页实际底部留白是否随之变化，并注意触控、返回桌面和键盘操作。试用结束后脚本会尝试恢复并核对原值。试用通过后才可正式应用该数值。恢复默认高度只停用本工具的高度覆盖。
5. 如果实际留白没有改变，即使资源读数改变也不要继续应用。底部留白由系统和应用共同决定，沉浸式应用、键盘或自行加间距的应用可能不跟随。0 dp 尤其可能造成底部按钮与手势冲突。两个方向使用相同 dp，应用不直接调整手势识别区域。
6. 启用自定义高度后，先点「恢复默认高度」再更换高度、切换显示状态、切换导航方式或卸载。卸载前也请点「恢复显示」。卸载本身不会执行撤销。正常重启后预计需要重新取得 Root 并重新设置，各机型的重启行为未经验证。

## 异常处理

- 确认应用获得 Root 授权。需要定位问题时，先点「查看运行记录」并复制本次输出，再查询状态。下一次操作会替换上次记录。
- 若停在三键模式，先恢复默认高度，然后从系统设置中手动选回手势导航。若临时 Root 已失效，可能需要重新授权才能恢复覆盖。
- 若启用高度失败，应用会尝试停用这一项。手机拒绝内部接口时，小白条的颜色功能仍可单独使用。退出、断电、强制结束进程和 Root 丢失都有可能中止回退。必要时用已授权的 Root 终端分别执行以下命令。未创建过的条目可能提示找不到。首行只撤销高度，后两行撤销颜色。恢复颜色后手动刷新导航。

```sh
cmd overlay disable --user 0 com.android.shell:XQCT72Inset05
cmd overlay disable --user 0 com.android.shell:XQCT72Handle02Light
cmd overlay disable --user 0 com.android.shell:XQCT72Handle02Dark
```

- 若上次操作被强制结束，等待两分钟并确认旧版脚本和应用都没有运行。仅在持续提示无法建立运行锁且确定没有操作时，可在 Root 终端执行 `rmdir /data/local/tmp/.xqct72-handle03-running` 删除遗留的空目录。
- 不需要清除系统界面数据、软重启、改写系统分区或更改安全策略。

## 实现与测试范围

- assets/handle.sh 为只处理固定操作的脚本。RootTask 只从本应用的签名资源读取脚本，对动作、高度、APK 路径进行检查，不接收外部命令。MainActivity 不根据外部 Intent 触发操作。
- 隐藏使用两项 SystemUI 透明色。自动切换使用系统同类别的导航包。高度独立使用一个框架资源覆盖，仅针对 navigation_bar_height 和 navigation_bar_height_landscape。
- 安卓 14 的 cmd overlay fabricate 整数入口拒绝尺寸类型。实验性高度功能在已获授权的 Root 进程中通过 app_process 调用本 APK 的 HeightTool，使用系统内部类型构造 dp 资源并提交给覆盖服务。厂商可以更改这些内部接口。若不支持会报错，应用不会修改系统安全策略。出厂值偏离预期时也会停止。
- 查询所示的系统高度来自资源解析。本页留白来自 WindowInsets.Type.navigationBars() 的 bottom，仅对应应用当前窗口。20 秒从目标资源读回成功后开始，操作系统调度和资源刷新可能延长总用时。
- checks 目录包含签名检查、对齐、安装包清单、主机模拟测试及 Android 14 框架数据结构检查。主机测试用模拟命令代替手机 Binder 和 su，可验证调用和回退逻辑，不能确认索尼系统已生效。没有在实体手机或 Android 模拟器上安装或进行视觉验证。

## 自行构建

Linux，JDK 21，Android SDK Platform 34，Build Tools 35.0.0，zip。安装包无第三方运行时依赖。从工程根目录执行，提供自己的签名证书和密码。请妥善保管自己的密钥。本次试用 APK 使用独立自签名证书，签名私钥未随源码提供。不同签名的构建不能直接覆盖安装，换签名前先恢复高度和小白条再卸载旧包。

```bash
export BT="$ANDROID_HOME/build-tools/35.0.0"
export ANDROID_JAR="$ANDROID_HOME/platforms/android-34/android.jar"
export KS="$HOME/handleonly.p12"
keytool -genkeypair -keystore "$KS" -alias handleonly -keyalg RSA -keysize 3072 -validity 7300
read -rs -p 'Keystore password: ' KS_PASS
export KS_PASS
bash build.sh
unset KS_PASS
```

测试需有 Python 3、JDK 21、mksh 和 dash。模拟命令只在临时测试目录工作。安卓框架数据结构测试额外使用 org.robolectric:android-all:14-robolectric-10818077，仅作测试，不打入 APK。

```bash
# 先完成构建，或将发布页的原版 APK 按原文件名放入 build/ 目录
python3 tests/test.py
mkdir -p build/probe
javac -cp "$ANDROID_ALL_JAR" -d build/probe src/cn/handleonly/xperia/HeightTool.java tests/CheckDimension.java
java -cp "build/probe:$ANDROID_ALL_JAR" cn.handleonly.xperia.CheckDimension
```
