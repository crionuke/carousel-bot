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

template_key() {
    sed -n 's/.*"templateKey"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p' <<<"${1}"
}

# The Template of a Task comes with it and stays in its drawing directory: nothing of it lives in the workspace.
unpack_template() {
    local TASK_ID="${1}" DRAWING_DIR="${2}" ARCHIVE="${2}/template.tar" TAKEN=0
    curl --silent --show-error --fail-with-body --output "${ARCHIVE}" \
        "${SERVICE_URL}/tasks/${TASK_ID}/template" \
        && tar -x -f "${ARCHIVE}" -C "${DRAWING_DIR}/template" \
        || TAKEN=1
    rm -f "${ARCHIVE}"
    return "${TAKEN}"
}

draw() {
    local DRAWING_DIR="${1}"
    (cd "${WORKSPACE}" && claude --model "${ANTHROPIC_MODEL}" -p "/generate-carousel ${DRAWING_DIR}" \
        --dangerously-skip-permissions --output-format json \
        >"${DRAWING_DIR}/claude.json" 2>"${DRAWING_DIR}/stderr.log")
}

title() {
    local DRAWING_DIR="${1}"
    (cd "${DRAWING_DIR}" && claude --model haiku -p "${TITLE_PROMPT}" --output-format json \
        <text.md >title.json 2>/dev/null) || return 0
    json_string "${DRAWING_DIR}/title.json" result | sed 's/\\n/ /g'
}

json_number() {
    local MATCH
    MATCH=$(grep --only-matching "\"${2}\"[[:space:]]*:[[:space:]]*[0-9][0-9.eE+-]*" "${1}" | head -n 1) || true
    echo "${MATCH##*:}"
}

json_string() {
    sed -n "s/.*\"${2}\"[[:space:]]*:[[:space:]]*\"\([^\"]*\)\".*/\1/p" "${1}"
}

reset_usage() {
    COST_USD=
    INPUT_TOKENS=0
    OUTPUT_TOKENS=0
    CACHE_READ_TOKENS=0
    DURATION_MS=0
    MODEL=
}

count_run() {
    local RUN="${1}" COST INPUT OUTPUT CACHED ELAPSED
    [[ -f "${RUN}" ]] || return 0
    COST=$(json_number "${RUN}" total_cost_usd)
    [[ -n "${COST}" ]] || return 0
    COST_USD=$(awk -v total="${COST_USD:-0}" -v run="${COST}" 'BEGIN { printf "%.6f", total + run }')
    INPUT=$(json_number "${RUN}" input_tokens)
    OUTPUT=$(json_number "${RUN}" output_tokens)
    CACHED=$(json_number "${RUN}" cache_read_input_tokens)
    ELAPSED=$(json_number "${RUN}" duration_ms)
    INPUT_TOKENS=$((INPUT_TOKENS + ${INPUT:-0}))
    OUTPUT_TOKENS=$((OUTPUT_TOKENS + ${OUTPUT:-0}))
    CACHE_READ_TOKENS=$((CACHE_READ_TOKENS + ${CACHED:-0}))
    DURATION_MS=$((DURATION_MS + ${ELAPSED:-0}))
    MODEL="${MODEL:-$(sed -n 's/.*"modelUsage"[[:space:]]*:[[:space:]]*{"\([^"]*\)".*/\1/p' "${RUN}")}"
}

usage_parts() {
    USAGE_PARTS=()
    [[ -n "${COST_USD}" ]] || return 0
    USAGE_PARTS=(--form-string "costUsd=${COST_USD}" --form-string "inputTokens=${INPUT_TOKENS}"
        --form-string "outputTokens=${OUTPUT_TOKENS}" --form-string "cacheReadTokens=${CACHE_READ_TOKENS}"
        --form-string "model=${MODEL}" --form-string "durationMs=${DURATION_MS}")
}

usage_fields() {
    [[ -n "${COST_USD}" ]] || return 0
    printf ',"costUsd":%s,"inputTokens":%s,"outputTokens":%s,"cacheReadTokens":%s,"model":"%s","durationMs":%s' \
        "${COST_USD}" "${INPUT_TOKENS}" "${OUTPUT_TOKENS}" "${CACHE_READ_TOKENS}" "${MODEL}" "${DURATION_MS}"
}

report() {
    local TASK_ID="${1}" DRAWING_DIR="${2}"
    reset_usage
    count_run "${DRAWING_DIR}/claude.json"
    local SLIDES=("${DRAWING_DIR}"/out/*.png)
    if [[ -e "${SLIDES[0]}" ]]; then
        local TITLE
        TITLE=$(title "${DRAWING_DIR}")
        count_run "${DRAWING_DIR}/title.json"
        usage_parts
        local PARTS=(--form-string "title=${TITLE}" "${USAGE_PARTS[@]}")
        local SLIDE
        for SLIDE in "${SLIDES[@]}"; do
            PARTS+=(-F "slides=@${SLIDE};type=image/png")
        done
        local REPLY
        if REPLY=$(curl --silent --show-error --fail-with-body "${PARTS[@]}" \
            "${SERVICE_URL}/tasks/${TASK_ID}/result"); then
            echo "Task ${TASK_ID} done: ${#SLIDES[@]} slides${COST_USD:+, \$${COST_USD}}"
        else
            echo "Task ${TASK_ID} rejected: ${REPLY}" >&2
        fi
    else
        local REASON REPLY
        REASON=$(tail -n 20 "${DRAWING_DIR}/stderr.log" | sed 's/["\\]/\\&/g' | tr '\n' ' ')
        if REPLY=$(curl --silent --show-error --fail-with-body -H 'content-type: application/json' \
            --data "{\"reason\":\"${REASON:-no slides drawn}\"$(usage_fields)}" \
            "${SERVICE_URL}/tasks/${TASK_ID}/failure"); then
            echo "Task ${TASK_ID} failed${COST_USD:+ after \$${COST_USD}}: ${REASON:-no slides drawn}" >&2
        else
            echo "Task ${TASK_ID} failure rejected: ${REPLY}" >&2
        fi
    fi
}

while true; do
    if TASK=$(next_task) && [[ -n "${TASK}" ]]; then
        TASK_ID=$(task_id "${TASK}")
        TEMPLATE_KEY=$(template_key "${TASK}")
        DRAWING_DIR="${TASKS}/${TASK_ID}/$(date -u +%Y%m%d-%H%M%S)"
        mkdir -p "${DRAWING_DIR}/out" "${DRAWING_DIR}/template"
        task_text "${TASK_ID}" >"${DRAWING_DIR}/text.md"
        echo "Task ${TASK_ID} taken into ${DRAWING_DIR}, template ${TEMPLATE_KEY}"
        if unpack_template "${TASK_ID}" "${DRAWING_DIR}"; then
            draw "${DRAWING_DIR}" || true
            report "${TASK_ID}" "${DRAWING_DIR}"
        else
            echo "Task ${TASK_ID} not drawn: template ${TEMPLATE_KEY} was not given out" >&2
        fi
    fi
    sleep "${POLL_INTERVAL}"
done
