#!/usr/bin/env bash
set -euo pipefail

: "${SERVICE_URL:?}"
if [[ $# -ne 2 ]]; then
    echo "usage: ${0} <task id> <reason>" >&2
    exit 2
fi

TASK_ID="${1}"

curl --silent --show-error --fail-with-body --write-out '%{http_code}\n' -H 'content-type: application/json' \
    --data "$(jq -n --arg reason "${2}" '{reason: $reason}')" "${SERVICE_URL}/tasks/${TASK_ID}/failure"
