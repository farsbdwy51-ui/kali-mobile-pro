#!/system/bin/sh
# Start Kali XFCE4 Desktop & VNC Display Server (:1 / Port 5901)

KALI_ROOT="${1:-$PWD/kali-arm64/rootfs}"
GEOMETRY="${2:-1280x720}"
DEPTH="${3:-24}"

mkdir -p "$KALI_ROOT/home/kali/.vnc"
cat > "$KALI_ROOT/home/kali/.vnc/xstartup" << 'EOF'
#!/bin/sh
unset SESSION_MANAGER
unset DBUS_SESSION_BUS_ADDRESS
export XDG_CURRENT_DESKTOP=XFCE
exec dbus-launch --exit-with-session startxfce4
EOF
chmod +x "$KALI_ROOT/home/kali/.vnc/xstartup" 2>/dev/null || true

echo "[XFCE] Configured xstartup for DISPLAY=:1 geometry=$GEOMETRY depth=$DEPTH (RFB port 5901)"
