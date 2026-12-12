#!/data/data/com.termux/files/usr/bin/bash
pkg install -y python termux-api >/dev/null 2>&1
cd "$(dirname "$0")"
echo "chat lancé sur http://localhost:8080"
termux-open-url http://localhost:8080 2>/dev/null
python -m http.server 8080
