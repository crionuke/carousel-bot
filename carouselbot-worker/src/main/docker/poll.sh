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
    local DRAWING_DIR="${1}"
    (cd "${WORKSPACE}" && claude --model "${ANTHROPIC_MODEL}" -p "/generate-carousel ${DRAWING_DIR}" \
        --dangerously-skip-permissions --output-format json \
        >"${DRAWING_DIR}/claude.json" 2>"${DRAWING_DIR}/stderr.log")
}

title() {
    local DRAWING_DIR="${1}" TITLE
    if TITLE=$(cd "${DRAWING_DIR}" && claude --model haiku -p "${TITLE_PROMPT}" <text.md 2>/dev/null); then
        tr '\n' ' ' <<<"${TITLE}"
    fi
}

report() {
    local TASK_ID="${1}" DRAWING_DIR="${2}"
    local SLIDES=("${DRAWING_DIR}"/out/*.png)
    if [[ -e "${SLIDES[0]}" ]]; then
        local PARTS=(--form-string "title=$(title "${DRAWING_DIR}")")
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
        REASON=$(tail -n 20 "${DRAWING_DIR}/stderr.log" | sed 's/["\\]/\\&/g' | tr '\n' ' ')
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
        DRAWING_DIR="${TASKS}/${TASK_ID}/$(date -u +%Y%m%d-%H%M%S)"
        mkdir -p "${DRAWING_DIR}/out"
        task_text "${TASK_ID}" >"${DRAWING_DIR}/text.md"
        echo "Task ${TASK_ID} taken into ${DRAWING_DIR}"
        draw "${DRAWING_DIR}" || true
        report "${TASK_ID}" "${DRAWING_DIR}"
    fi
    sleep "${POLL_INTERVAL}"
done
