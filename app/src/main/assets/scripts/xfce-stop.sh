#!/system/bin/sh
# Stop Kali XFCE4 Desktop & VNC Server cleanly

echo "[XFCE] Stopping VNC server on :1 and XFCE session..."
if command -v vncserver >/dev/null 2>&1; then
    vncserver -kill :1 >/dev/null 2>&1 || true
fi
pkill -f xfce4-session >/dev/null 2>&1 || true
echo "[OK] XFCE session stopped."
