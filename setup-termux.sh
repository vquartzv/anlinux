#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail

pkg update -y
pkg install proot-distro termux-x11-nightly x11-repo -y
proot-distro install debian || true
proot-distro login debian -- apt update
proot-distro login debian -- apt install xfce4 dbus-x11 -y

mkdir -p "$HOME/linux-mobile" "$HOME/.termux"
cat > "$HOME/linux-mobile/start-linux.sh" <<'EOF'
#!/data/data/com.termux/files/usr/bin/bash
termux-x11 :0 >/dev/null 2>&1 &
sleep 2
proot-distro login debian --shared-tmp -- \
  bash -lc 'export DISPLAY=:0; dbus-launch --exit-with-session startxfce4'
EOF

cat > "$HOME/linux-mobile/stop-linux.sh" <<'EOF'
#!/data/data/com.termux/files/usr/bin/bash
pkill -f 'startxfce4|xfce4-session|termux-x11' 2>/dev/null || true
EOF

touch "$HOME/.termux/termux.properties"
if ! grep -q '^allow-external-apps=true' "$HOME/.termux/termux.properties"; then
  printf '\nallow-external-apps=true\n' >> "$HOME/.termux/termux.properties"
fi
chmod +x "$HOME/linux-mobile/"*.sh

echo
echo "Setup complete. Fully close and reopen Termux, then install/run Linux Mobile APK."
echo "Install and open the Termux:X11 Android app before tapping Desktop."
