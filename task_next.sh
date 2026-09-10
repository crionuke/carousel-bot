#!/usr/bin/env bash
set -euo pipefail

: "${SERVICE_URL:?}"

curl --silent --show-error --fail-with-body --write-out '%{http_code}\n' "${SERVICE_URL}/tasks/next"
