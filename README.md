# Linux Mobile v0.1

Native Android launcher (Kotlin + Jetpack Compose) for a no-root Debian/PRoot + Termux:X11 setup.

## What this build does

- Provides a native Android dashboard.
- Sends start/stop shell commands to Termux using `com.termux.RUN_COMMAND`.
- Opens Termux and Termux:X11.
- Clearly reports GPU acceleration as unverified.

It does **not** bundle Debian, Termux, an X server, or GPU drivers. It is not a full Linux kernel and does not bypass Android's hardware/SELinux restrictions.

## Requirements on the phone

1. Install Termux from F-Droid: https://f-droid.org/packages/com.termux/
2. Install Termux:X11 Android app: https://github.com/termux/termux-x11/releases
3. In Termux run:

```bash
pkg update -y
pkg install proot-distro termux-x11-nightly x11-repo -y
proot-distro install debian
proot-distro login debian -- apt update
proot-distro login debian -- apt install xfce4 dbus-x11 -y
mkdir -p ~/linux-mobile
```

4. Enable Termux external commands by adding this line to `~/.termux/termux.properties`:

```properties
allow-external-apps=true
```

Then fully stop and restart Termux.

5. Create `~/linux-mobile/start-linux.sh`:

```bash
#!/data/data/com.termux/files/usr/bin/bash
termux-x11 :0 >/dev/null 2>&1 &
sleep 2
proot-distro login debian --shared-tmp -- \
  bash -lc 'export DISPLAY=:0; dbus-launch --exit-with-session startxfce4'
```

6. Create `~/linux-mobile/stop-linux.sh`:

```bash
#!/data/data/com.termux/files/usr/bin/bash
pkill -f 'startxfce4|xfce4-session|termux-x11' 2>/dev/null || true
```

7. Make scripts executable:

```bash
chmod +x ~/linux-mobile/*.sh
```

The app expects the Termux package name `com.termux` and Termux:X11 package name `com.termux.x11`.

## Build APK

### GitHub Actions (easiest)

1. Create a new GitHub repository and upload this project.
2. The included workflow `.github/workflows/build.yml` runs on push.
3. Open the repository's **Actions** tab.
4. Download the `LinuxMobile-debug-apk` artifact from the completed workflow.
5. Install the APK on the phone. Android may ask permission to install from that source.

### Android Studio

Open the project folder in Android Studio (JDK 17, Android SDK 35), then run **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Important integration note

Termux's RUN_COMMAND interface requires `allow-external-apps=true` and the caller must hold `com.termux.permission.RUN_COMMAND`. The app sends the command to Termux; it does not execute Linux directly inside its own process.

## GPU

The current Turnip test reported `gpu_id=6812` as unsupported. This app intentionally does not claim Vulkan/OpenGL acceleration. A compatible Mesa/Turnip build and successful `vulkaninfo --summary` inside the intended environment are required before marking GPU acceleration as working.
