[简体中文](README.md) · English

# HandleOnly · Gesture handle toggle v0.5.2 Trial

Hide or restore the small bar at the bottom of the screen while keeping gesture navigation enabled. Hiding the handle makes it transparent. To reduce the space below apps, use the separate experimental height control.

## Compatibility and testing

**The author has only tested HandleOnly on a Sony Xperia 1 IV (mainland China XQ-CT72, Android 14, build 64.2.F.2.233).** The confirmed working version was v0.5.1. **v0.5.2 has not been tested on a physical phone.**

This trial removes model and firmware checks. It still requires Android 14 (API 34), owner user 0 and root via `su`. Temporary root is sufficient. Other phones can try it, but navigation overlays, colors and default heights vary. The app may refuse a change or fail to restore navigation.

> **Upgrading from v0.5.1?** This APK uses a different signing key. Restore the default height and show the handle in the old app, confirm both changes, then uninstall it before installing v0.5.2. An in-place update will fail.

Start with a status query. Keep the recovery commands accessible on another device. Test hiding and restoring the handle before trying height changes. Stop if navigation or resource readings look unexpected. The `XQCT72` overlay names are retained for recovery on all models.

**[Download the v0.5.2 APK](https://github.com/liangtju/HandleOnly/raw/refs/heads/main/downloads/HandleOnly_v0.5.2.apk)** · [Release notes and source](https://github.com/liangtju/HandleOnly/releases/tag/v0.5.2) · [SHA-256 checksum](checks/SHA256SUMS)

> **Before uninstalling**, restore the default height and show the handle again. Uninstalling leaves system overlays in place.

## Permissions and installation

HandleOnly does not install root, start at boot or require Termux. It requests no internet, storage, accessibility or overlay-window permissions. Root grants broad access, so verify the APK and its source before granting it. Opening the app does not request root. Actions, including status queries, run the bundled script through `su`.

1. Install the signed APK and open **手势条开关**. The interface is in Chinese. Tap **查询状态** (Check status) and grant root to `cn.handleonly.xperia` in your root manager, such as ReSukiSU.
2. If you used v0.2 or v0.3, the app reuses the existing color overlays. Leave them in place and stop running the older scripts.
3. On **小白条** (Gesture handle), tap **隐藏小白条** (Hide) or **恢复显示** (Show). Auto-refresh briefly switches to three-button navigation and back. Keep the screen unlocked and let the operation finish. If prompted to refresh manually, switch to three-button navigation in Android settings, then back to gestures.

## Experimental bottom bar height

1. Open **底栏高度** (Bottom bar height) and check the status. The height feature assumes the stock height in gesture mode is 24 dp in both orientations.
2. Choose a height from 0 to 23 dp in 1 dp steps. Start with **16 dp** and tap **试用 20 秒** (Try for 20 seconds). Check the actual gap, bottom buttons, Home gesture and keyboard. At 0 dp, gestures may interfere with buttons.
3. The timer starts after the script reads back the requested value. The script then attempts to restore and verify the original height. Allow extra time for system updates.
4. If the gap stays the same, stop even if the reported height changed. Apps and keyboards may manage their own spacing. Only after a successful trial can you tap **应用高度** (Apply height). Both orientations use the same value.
5. Tap **恢复默认高度** (Restore default height) before changing the height again, switching handle visibility or navigation mode, or uninstalling. After rebooting, you may need to regain root and reapply changes. Reboot behavior remains unverified.

## Recovery

- Tap **查看运行记录** (View log) and copy the output before checking status again. Each action replaces the previous log.
- If stuck in three-button mode, restore the default height and select gesture navigation in Android settings. Renew root access if necessary.
- If the system rejects the height API, the color controls can still work independently. The app attempts to disable a failed height change. Force-stopping the app, power loss or loss of root can interrupt recovery.
- If needed, run the following commands individually in a root shell on the phone running HandleOnly. The first disables the height override. The other two disable the color overrides. Missing entries can report an error. Refresh navigation manually afterward.

```sh
cmd overlay disable --user 0 com.android.shell:XQCT72Inset05
cmd overlay disable --user 0 com.android.shell:XQCT72Handle02Light
cmd overlay disable --user 0 com.android.shell:XQCT72Handle02Dark
```

- If an interrupted action leaves a lock, wait two minutes and confirm that neither the app nor older scripts are running. Only if the lock error persists, run `rmdir /data/local/tmp/.xqct72-handle03-running` in a root shell to remove the empty lock directory.

## Implementation and tests

[The bundled script](assets/handle.sh) uses two transparent SystemUI color overlays. The separate height overlay targets `navigation_bar_height` and `navigation_bar_height_landscape`. HeightTool runs through `app_process` and uses internal Android APIs. The reported system height comes from resources. The displayed gap measures the app window’s bottom navigation inset.

The earlier v0.5.1 release (version code 6) fixed a startup crash by moving system bar styling into the day and night themes. It can update the original v0.5.0 APK in place with the same signing certificate.

The [test records](checks/) include signing, alignment and mock command checks. Android 14 Robolectric launch tests passed in day, night and landscape configurations for v0.5.1. These automated tests do not exercise root on a physical phone.

## Build from source

Use Linux, JDK 21, Android SDK Platform 34, Build Tools 35.0.0 and zip. Run these commands from the repository root. Generate a keystore only once and keep it private. The original signing key is excluded. To install a differently signed build, restore the height and handle first, then uninstall the previous APK.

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

Host tests require Python 3, JDK 21, mksh and dash. For the framework dimension test, set `ANDROID_ALL_JAR` to the path of `org.robolectric:android-all:14-robolectric-10818077`.

```bash
# Build first or copy the APK from downloads/ into build/ without renaming it.
python3 tests/test.py
mkdir -p build/probe
javac -cp "$ANDROID_ALL_JAR" -d build/probe src/cn/handleonly/xperia/HeightTool.java tests/CheckDimension.java
java -cp "build/probe:$ANDROID_ALL_JAR" cn.handleonly.xperia.CheckDimension
```
