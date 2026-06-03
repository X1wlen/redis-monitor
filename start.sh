#!/usr/bin/env bash
set -e

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "==> 启动 Easy Monitor 后端..."
cd "$ROOT_DIR/backend"
mvn spring-boot:run
