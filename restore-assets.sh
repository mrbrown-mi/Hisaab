#!/bin/sh
# Restore binary assets from assets-base64/ (logo, launcher icons, category icons)
set -e
cd "$(dirname "$0")"
for f in assets-base64/*.b64; do
  base=$(basename "$f" .b64)
  # first two underscore groups are res/<dir>, rest is filename
  dir=$(echo "$base" | cut -d_ -f1-2 | tr _ /)
  file=$(echo "$base" | cut -d_ -f3-)
  mkdir -p "$dir"
  base64 -d "$f" > "$dir/$file"
  echo "restored $dir/$file"
done
