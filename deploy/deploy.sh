#!/usr/bin/env bash
set -euo pipefail

APP_DIR="${DEPLOY_DIR:-/opt/zafiran-client}"
RELEASES_DIR="${APP_DIR}/releases"
CURRENT_LINK="${APP_DIR}/current.jar"
PREVIOUS_LINK="${APP_DIR}/previous.jar"
SERVICE_NAME="${2:-zafiran-client.service}"

if [ "$#" -lt 1 ]; then
    echo "Usage: $0 /opt/zafiran-client/releases/zafiran-client-<sha>.jar [service-name]" >&2
    exit 2
fi

RELEASE_JAR="$1"

if [ ! -f "$RELEASE_JAR" ]; then
    echo "Release jar does not exist: $RELEASE_JAR" >&2
    exit 2
fi

mkdir -p "$RELEASES_DIR"

if [ -L "$CURRENT_LINK" ]; then
    CURRENT_TARGET="$(readlink "$CURRENT_LINK")"
    if [ -n "$CURRENT_TARGET" ] && [ -f "$CURRENT_TARGET" ]; then
        ln -sfn "$CURRENT_TARGET" "$PREVIOUS_LINK"
    fi
fi

ln -sfn "$RELEASE_JAR" "$CURRENT_LINK"

if ! sudo systemctl restart "$SERVICE_NAME"; then
    echo "Service restart failed, rolling back symlink" >&2
    if [ -L "$PREVIOUS_LINK" ]; then
        ln -sfn "$(readlink "$PREVIOUS_LINK")" "$CURRENT_LINK"
        sudo systemctl restart "$SERVICE_NAME" || true
    fi
    exit 1
fi

if ! sudo systemctl is-active --quiet "$SERVICE_NAME"; then
    echo "Service is not active after restart, rolling back symlink" >&2
    if [ -L "$PREVIOUS_LINK" ]; then
        ln -sfn "$(readlink "$PREVIOUS_LINK")" "$CURRENT_LINK"
        sudo systemctl restart "$SERVICE_NAME" || true
    fi
    sudo systemctl status "$SERVICE_NAME" --no-pager || true
    exit 1
fi

sudo systemctl status "$SERVICE_NAME" --no-pager
ls -1t "$RELEASES_DIR"/*.jar 2>/dev/null | tail -n +6 | xargs -r rm -f
