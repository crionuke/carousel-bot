#!/usr/bin/env bash
# Asks the service for a Task every POLL_INTERVAL seconds and hands each one to Claude Code.
set -euo pipefail

: "${SERVICE_URL:?}"
: "${POLL_INTERVAL:?}"
if [[ -z "${ANTHROPIC_API_KEY:-}" && -z "${CLAUDE_CODE_OAUTH_TOKEN:-}" ]]; then
    echo "Neither ANTHROPIC_API_KEY nor CLAUDE_CODE_OAUTH_TOKEN is set" >&2
    exit 1
fi

workspace=/home/worker/workspace
tasks=/home/worker/tasks

# Prints the Task as the service gave it, or nothing when no Task waits.
next_task() {
    curl --silent --show-error --fail-with-body "${SERVICE_URL}/tasks/next"
}

# The Task body is JSON of {id, text}; the fields are taken without jq, one per line.
task_id() {
    sed -n 's/.*"id"[[:space:]]*:[[:space:]]*\([0-9][0-9]*\).*/\1/p' <<<"$1"
}

task_text() {
    # TODO: unescape the JSON string; the text goes to text.md as the Author wrote it.
    sed -n 's/.*"text"[[:space:]]*:[[:space:]]*"\(.*\)".*/\1/p' <<<"$1"
}

draw() {
    local dir="$1"
    # TODO: the prompt names the Task directory; the skill reads text.md and leaves the Slides in out/.
    (cd "$workspace" && claude -p "/generate-carousel ${dir}" --dangerously-skip-permissions 2>"${dir}/stderr.log")
}

report() {
    local id="$1" dir="$2"
    local slides=("$dir"/out/*.png)
    if [[ -e "${slides[0]}" ]]; then
        local parts=()
        for slide in "${slides[@]}"; do
            parts+=(-F "slides=@${slide};type=image/png")
        done
        curl --silent --show-error --fail-with-body "${parts[@]}" "${SERVICE_URL}/tasks/${id}/result"
        echo "Task ${id} done: ${#slides[@]} slides"
    else
        local reason
        reason=$(tail -n 20 "${dir}/stderr.log" | sed 's/["\\]/\\&/g' | tr '\n' ' ')
        curl --silent --show-error --fail-with-body -H 'content-type: application/json' \
            --data "{\"reason\":\"${reason:-no slides drawn}\"}" "${SERVICE_URL}/tasks/${id}/failure"
        echo "Task ${id} failed: ${reason:-no slides drawn}" >&2
    fi
}

while true; do
    if task=$(next_task) && [[ -n "$task" ]]; then
        id=$(task_id "$task")
        dir="${tasks}/${id}"
        mkdir -p "${dir}/out"
        task_text "$task" >"${dir}/text.md"
        echo "Task ${id} taken"
        draw "$dir" || true
        report "$id" "$dir"
        rm -rf "$dir"
    fi
    sleep "$POLL_INTERVAL"
done
