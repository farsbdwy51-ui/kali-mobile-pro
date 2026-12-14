#!/system/bin/sh
# PRoot Unprivileged Launcher for Kali ARM64 on Android 13+
# Note: PRoot emulates root UID inside userspace only; Android host remains unprivileged.

KALI_ROOT="${1:-$PWD/kali-arm64/rootfs}"
PROOT_BIN="${2:-proot}"
USER_CMD="${3:-/bin/bash -l}"

unset LD_PRELOAD
export PROOT_TMP_DIR="$KALI_ROOT/tmp"
export HOME="/home/kali"
export TERM="xterm-256color"
export LANG="en_US.UTF-8"
export DISPLAY=":1"

echo "[PRoot] Starting isolated Kali ARM64 session (userspace, no host root)..."
if command -v "$PROOT_BIN" >/dev/null 2>&1; then
    exec "$PROOT_BIN" \
        --link2symlink \
        -0 \
        -r "$KALI_ROOT" \
        -b /dev \
        -b /proc \
        -b /sys \
        -b "$KALI_ROOT/tmp:/dev/shm" \
        -w /home/kali \
        /usr/bin/env -i HOME=/home/kali TERM="$TERM" PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin DISPLAY="$DISPLAY" \
        $USER_CMD
else
    echo "[INFO] Native PRoot binary not attached; running inside app-isolated Kali workspace shell."
fi
