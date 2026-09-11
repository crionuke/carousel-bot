#!/usr/bin/env bash
set -euo pipefail

: "${TELEGRAM_BOT_TOKEN:?}"

API="https://api.telegram.org/bot${TELEGRAM_BOT_TOKEN}"
ICON="$(dirname "${0}")/icon.png"

if [[ ! -f "${ICON}" ]]; then
    echo "${ICON} not found" >&2
    exit 1
fi

NAME_EN="Generate a Carousel"
SHORT_DESCRIPTION_EN="I turn your text into a carousel: up to ten PNG slides in one album."
DESCRIPTION_EN="Send any text and get a carousel back: up to ten PNG slides in one album. \
Claude Code draws them, which takes a few minutes. Press Start to try — the bot itself speaks Russian."
COMMANDS_EN='[{"command":"start","description":"what the bot does"},
              {"command":"balance","description":"carousels left"},
              {"command":"contact","description":"how to reach the maintainer"},
              {"command":"status","description":"your tasks"}]'

NAME_RU="Сгенерить Карусель"
SHORT_DESCRIPTION_RU="Собираю из текста карусель: до десяти PNG-слайдов одним альбомом."
DESCRIPTION_RU="Пришли любой текст — и получишь карусель: до десяти PNG-слайдов одним альбомом. \
Слайды рисует Claude Code, на это уходит несколько минут. Нажми «Начать», чтобы попробовать."
COMMANDS_RU='[{"command":"start","description":"что умеет бот"},
              {"command":"balance","description":"сколько каруселей осталось"},
              {"command":"contact","description":"как связаться с автором"},
              {"command":"status","description":"твои задачи"}]'

setup() {
    local METHOD="${1}" LANGUAGE="${2}" FIELDS="${3}"
    printf '%s %s ' "${METHOD}" "${LANGUAGE:-default}"
    curl --silent --show-error --fail-with-body --write-out ' %{http_code}\n' -H 'content-type: application/json' \
        --data "{${FIELDS}${LANGUAGE:+,\"language_code\":\"${LANGUAGE}\"}}" "${API}/${METHOD}"
}

setup setMyCommands '' "\"commands\":${COMMANDS_EN}"
setup setMyCommands ru "\"commands\":${COMMANDS_RU}"
setup setMyDescription '' "\"description\":\"${DESCRIPTION_EN}\""
setup setMyDescription ru "\"description\":\"${DESCRIPTION_RU}\""
setup setMyShortDescription '' "\"short_description\":\"${SHORT_DESCRIPTION_EN}\""
setup setMyShortDescription ru "\"short_description\":\"${SHORT_DESCRIPTION_RU}\""
# One photo for every language, and multipart rather than JSON, so `setup` does not fit.
printf 'setMyProfilePhoto '
curl --silent --show-error --fail-with-body --write-out ' %{http_code}\n' \
    -F 'photo={"type":"static","photo":"attach://icon"}' -F "icon=@${ICON};type=image/png" \
    "${API}/setMyProfilePhoto"
# Telegram limits how often a bot's name changes, so a refusal here does not fail the setup.
setup setMyName '' "\"name\":\"${NAME_EN}\"" || echo "setMyName default refused, the name stays" >&2
setup setMyName ru "\"name\":\"${NAME_RU}\"" || echo "setMyName ru refused, the name stays" >&2
