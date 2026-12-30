#!/usr/bin/env bash
set -euo pipefail

APP_DIR=/opt/fraud-engine
sudo mkdir -p "$APP_DIR"
sudo chown "$USER":"$USER" "$APP_DIR"
git clone "${REPO_URL:-https://github.com/YOUR_ORG/fraud-engine.git}" "$APP_DIR" || true
cd "$APP_DIR"
sudo docker compose up -d --build
sudo docker compose ps
