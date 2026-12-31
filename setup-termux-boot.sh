#!/data/data/com.termux/files/usr/bin/bash
# ==============================================================================
# NEO Termux:Boot Setup
# Installs start-neo into ~/.termux/boot/ to run Qwen automatically on boot.
# ==============================================================================

BOOT_DIR="$HOME/.termux/boot"
mkdir -p "$BOOT_DIR"

cat << 'EOF' > "$BOOT_DIR/start-neo"
#!/data/data/com.termux/files/usr/bin/bash
termux-wake-lock
sleep 5
bash $HOME/start-neo.sh
EOF

chmod +x "$BOOT_DIR/start-neo"
cp start-neo.sh "$HOME/start-neo.sh"
chmod +x "$HOME/start-neo.sh"

echo "[✓] Termux:Boot auto-start configured at $BOOT_DIR/start-neo"
echo "[✓] To test run now: bash ~/start-neo.sh"
