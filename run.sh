#!/usr/bin/env bash
# Run the packaged game.
set -euo pipefail

cd "$(dirname "$0")"

if [[ ! -f Ice-Cream-Wars.jar ]]; then
	echo "Ice-Cream-Wars.jar not found. Building it first..."
	./build.sh
fi

exec java -jar Ice-Cream-Wars.jar "$@"
