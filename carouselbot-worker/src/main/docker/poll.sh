#!/usr/bin/env bash
set -euo pipefail

: "${SERVICE_URL:?}"
: "${POLL_INTERVAL:?}"
: "${ANTHROPIC_MODEL:?}"
if [[ -z "${ANTHROPIC_API_KEY:-}" && -z "${CLAUDE_CODE_OAUTH_TOKEN:-}" ]]; then
    echo "Neither ANTHROPIC_API_KEY nor CLAUDE_CODE_OAUTH_TOKEN is set" >&2
    exit 1
fi

WORKSPACE=/home/worker/workspace
TASKS=/home/worker/tasks
TITLE_PROMPT="Title the text below in the language it is written in: one line, at most 60 characters, \
no quotes, no trailing period. Answer with the title alone."

next_task() {
    curl --silent --show-error --fail-with-body "${SERVICE_URL}/tasks/next"
}

task_id() {
    sed -n 's/.*"id"[[:space:]]*:[[:space:]]*\([0-9][0-9]*\).*/\1/p' <<<"${1}"
}

task_text() {
    curl --silent --show-error --fail-with-body "${SERVICE_URL}/tasks/${1}/text"
}

draw() {
    local TASK_DIR="${1}"
    (cd "${WORKSPACE}" && claude --model "${ANTHROPIC_MODEL}" -p "/generate-carousel ${TASK_DIR}" \
        --dangerously-skip-permissions --output-format json \
        >"${TASK_DIR}/claude.json" 2>"${TASK_DIR}/stderr.log")
}

title() {
    local TASK_DIR="${1}" TITLE
    if TITLE=$(cd "${TASK_DIR}" && claude --model haiku -p "${TITLE_PROMPT}" <text.md 2>/dev/null); then
        tr '\n' ' ' <<<"${TITLE}"
    fi
}

report() {
    local TASK_ID="${1}" TASK_DIR="${2}"
    local SLIDES=("${TASK_DIR}"/out/*.png)
    if [[ -e "${SLIDES[0]}" ]]; then
        local PARTS=(--form-string "title=$(title "${TASK_DIR}")")
        local SLIDE
        for SLIDE in "${SLIDES[@]}"; do
            PARTS+=(-F "slides=@${SLIDE};type=image/png")
        done
        local REPLY
        if REPLY=$(curl --silent --show-error --fail-with-body "${PARTS[@]}" \
            "${SERVICE_URL}/tasks/${TASK_ID}/result"); then
            echo "Task ${TASK_ID} done: ${#SLIDES[@]} slides"
        else
            echo "Task ${TASK_ID} rejected: ${REPLY}" >&2
        fi
    else
        local REASON REPLY
        REASON=$(tail -n 20 "${TASK_DIR}/stderr.log" | sed 's/["\\]/\\&/g' | tr '\n' ' ')
        if REPLY=$(curl --silent --show-error --fail-with-body -H 'content-type: application/json' \
            --data "{\"reason\":\"${REASON:-no slides drawn}\"}" "${SERVICE_URL}/tasks/${TASK_ID}/failure"); then
            echo "Task ${TASK_ID} failed: ${REASON:-no slides drawn}" >&2
        else
            echo "Task ${TASK_ID} failure rejected: ${REPLY}" >&2
        fi
    fi
}

while true; do
    if TASK=$(next_task) && [[ -n "${TASK}" ]]; then
        TASK_ID=$(task_id "${TASK}")
        TASK_DIR="${TASKS}/${TASK_ID}"
        rm -rf "${TASK_DIR}"
        mkdir -p "${TASK_DIR}/out"
        task_text "${TASK_ID}" >"${TASK_DIR}/text.md"
        echo "Task ${TASK_ID} taken"
        draw "${TASK_DIR}" || true
        report "${TASK_ID}" "${TASK_DIR}"
    fi
    sleep "${POLL_INTERVAL}"
done
