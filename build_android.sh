#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
[[ $# == 1 && $1 =~ ^[1-9][0-9]*$ ]] || { echo "Usage: $0 RELEASE_NUMBER" >&2; exit 2; }
docker buildx build --file docker/Dockerfile --target artifacts \
    --build-arg "RELEASE_NUMBER=$1" --output type=local,dest=build/android/release .
