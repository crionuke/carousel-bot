#!/usr/bin/env bash
set -euo pipefail

: "${SERVICE_URL:?}"
if [[ $# -ne 2 ]]; then
    echo "usage: ${0} <task id> <reason>" >&2
    exit 2
fi

TASK_ID="${1}"
REASON=$(sed 's/["\\]/\\&/g' <<<"${2}")

curl --silent --show-error --fail-with-body --write-out '%{http_code}\n' -H 'content-type: application/json' \
    --data "{\"reason\":\"${REASON}\"}" "${SERVICE_URL}/tasks/${TASK_ID}/failure"
