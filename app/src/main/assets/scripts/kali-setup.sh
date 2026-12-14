#!/system/bin/sh
# Kali Linux ARM64 PRoot Setup Script (Non-Root Userspace)
# Official Kali NetHunter ARM64 Rootfs Bootstrapper

set -e

KALI_ROOT="${1:-$PWD/kali-arm64/rootfs}"
ROOTFS_ARCHIVE="${2:-}"
EXPECTED_SHA256="${3:-}"

echo "[Kali Mobile Pro] Initializing ARM64 PRoot directory structure at: $KALI_ROOT"
mkdir -p "$KALI_ROOT"/{bin,etc,home/kali,opt,root,tmp,usr/bin,usr/local/bin,var/log,var/cache/apt}
chmod 1777 "$KALI_ROOT/tmp" 2>/dev/null || true

if [ -n "$ROOTFS_ARCHIVE" ] && [ -f "$ROOTFS_ARCHIVE" ]; then
    if [ -n "$EXPECTED_SHA256" ]; then
        ACTUAL_SHA256=$(sha256sum "$ROOTFS_ARCHIVE" | awk '{print $1}')
        if [ "$ACTUAL_SHA256" != "$EXPECTED_SHA256" ]; then
            echo "[ERROR] SHA-256 verification failed!"
            echo "Expected: $EXPECTED_SHA256"
            echo "Actual:   $ACTUAL_SHA256"
            exit 1
        fi
        echo "[OK] SHA-256 verified: $ACTUAL_SHA256"
    fi
    echo "[Kali Mobile Pro] Extracting rootfs archive..."
    tar -xJf "$ROOTFS_ARCHIVE" -C "$KALI_ROOT" --exclude='dev/*' || true
fi

# Configure DNS & Kali Rolling Apt Sources
cat > "$KALI_ROOT/etc/resolv.conf" << 'EOF'
nameserver 1.1.1.1
nameserver 8.8.8.8
EOF

mkdir -p "$KALI_ROOT/etc/apt"
cat > "$KALI_ROOT/etc/apt/sources.list" << 'EOF'
deb https://http.kali.org/kali kali-rolling main contrib non-free non-free-firmware
EOF

cat > "$KALI_ROOT/etc/os-release" << 'EOF'
PRETTY_NAME="Kali GNU/Linux Rolling (ARM64 PRoot)"
NAME="Kali GNU/Linux"
ID=kali
ID_LIKE=debian
VERSION_ID="2026.4"
HOME_URL="https://www.kali.org/"
EOF

echo "[OK] Kali ARM64 PRoot workspace configured."
