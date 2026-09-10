#!/usr/bin/env bash
set -euo pipefail

: "${SERVICE_URL:?}"
if [[ $# -lt 2 ]]; then
    echo "usage: ${0} <task id> <slide.png>..." >&2
    exit 2
fi

TASK_ID="${1}"
shift
PARTS=()
for SLIDE in "$@"; do
    PARTS+=(-F "slides=@${SLIDE};type=image/png")
done

curl --silent --show-error --fail-with-body --write-out '%{http_code}\n' "${PARTS[@]}" \
    "${SERVICE_URL}/tasks/${TASK_ID}/result"
