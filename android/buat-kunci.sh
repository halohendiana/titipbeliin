#!/usr/bin/env bash
# Membuat kunci tanda tangan tetap dan menyimpannya di GitHub Secrets. Jalankan sekali saja.
set -euo pipefail
REPO=halohendiana/titipbeliin
FOLDER="${FOLDER_KUNCI:-$HOME/kunci-titipbeliin}"

if [[ -e "$FOLDER" ]]; then
  echo "Kunci sudah ada di $FOLDER. Dibatalkan supaya tidak tertimpa." >&2
  exit 1
fi
if [[ -z "${TANPA_GITHUB:-}" ]]; then
  gh auth status >/dev/null || { echo "Jalankan dulu: gh auth login" >&2; exit 1; }
  if gh secret list -R "$REPO" | grep -q '^KUNCI_BASE64'; then
    echo "Repo sudah punya kunci. Dibatalkan supaya tidak tertimpa." >&2
    exit 1
  fi
fi

umask 077
mkdir -p "$FOLDER"
openssl rand -hex 24 | tr -d '\n' > "$FOLDER/sandi.txt"
openssl req -x509 -newkey rsa:3072 -sha256 -days 10950 -nodes -subj "/CN=TitipBeliin" \
  -keyout "$FOLDER/sementara.pem" -out "$FOLDER/sertifikat.pem" 2>/dev/null
openssl pkcs12 -export -name titipbeliin -inkey "$FOLDER/sementara.pem" -in "$FOLDER/sertifikat.pem" \
  -keypbe PBE-SHA1-3DES -certpbe PBE-SHA1-3DES -macalg sha1 \
  -out "$FOLDER/kunci.p12" -passout "file:$FOLDER/sandi.txt"
rm "$FOLDER/sementara.pem"

if [[ -z "${TANPA_GITHUB:-}" ]]; then
  base64 < "$FOLDER/kunci.p12" | tr -d '\n' | gh secret set KUNCI_BASE64 -R "$REPO"
  gh secret set KUNCI_SANDI -R "$REPO" < "$FOLDER/sandi.txt"
fi
echo "Selesai. Cadangkan folder $FOLDER ke tempat aman."
