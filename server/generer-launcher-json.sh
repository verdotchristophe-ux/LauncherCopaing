#!/usr/bin/env bash
# Génère server/launcher/launcher.json à partir du jar du launcher à publier.
# Usage : server/generer-launcher-json.sh chemin/vers/LauncherCopaings.jar
set -euo pipefail

JAR="${1:?Usage : $0 chemin/vers/LauncherCopaings.jar}"
URL="https://minecraft.latavernedescomplotistes.fr/launcher/LauncherCopaings.jar"
OUT="$(dirname "$0")/launcher/launcher.json"

SHA1="$(sha1sum "$JAR" | cut -d' ' -f1)"
SIZE="$(stat -c %s "$JAR")"

cat > "$OUT" <<JSON
{
  "extfiles": [
    {
      "path": "LauncherCopaings.jar",
      "downloadURL": "$URL",
      "sha1": "$SHA1",
      "size": $SIZE,
      "update": true
    }
  ]
}
JSON

echo "✅ $OUT généré (sha1=$SHA1, taille=$SIZE octets)"
echo "   À envoyer sur le site : $OUT et le jar, renommé LauncherCopaings.jar, dans /launcher/"
