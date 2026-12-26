#!/bin/bash
# Builds villager-pick-up.zip, ready to drop into a world's datapacks folder.
set -euo pipefail
cd "$(dirname "$0")"
rm -f villager-pick-up.zip
zip -qrX villager-pick-up.zip pack.mcmeta data -x '*.DS_Store'
