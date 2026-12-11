#!/bin/sh
# Restores binary icon/logo assets from base64 copies (assets-base64/).
# Needed because the initial upload to GitHub was text-only.
set -e
cd "$(dirname "$0")"
restore() {
  mkdir -p "$(dirname "$2")"
  base64 -d "assets-base64/$1" > "$2"
  echo "restored $2"
}
restore res_drawable-nodpi_ic_launcher_foreground.jpg.b64 res/drawable-nodpi/ic_launcher_foreground.jpg
restore res_drawable-nodpi_logo.jpg.b64 res/drawable-nodpi/logo.jpg
restore res_mipmap-hdpi_ic_launcher.png.b64 res/mipmap-hdpi/ic_launcher.png
restore res_mipmap-mdpi_ic_launcher.png.b64 res/mipmap-mdpi/ic_launcher.png
restore res_mipmap-xhdpi_ic_launcher.png.b64 res/mipmap-xhdpi/ic_launcher.png
restore res_mipmap-xxhdpi_ic_launcher.png.b64 res/mipmap-xxhdpi/ic_launcher.png
restore res_mipmap-xxxhdpi_ic_launcher.png.b64 res/mipmap-xxxhdpi/ic_launcher.png
