#!/usr/bin/env bash
set -euo pipefail

: "${SERVICE_URL:?}"

curl --silent --show-error --fail-with-body "${SERVICE_URL}/tasks"
echo
