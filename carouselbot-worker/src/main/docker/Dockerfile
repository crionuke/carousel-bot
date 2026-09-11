FROM mcr.microsoft.com/playwright:v1.63.0-noble

# poll.sh reads the service's answers and Claude Code's session logs with jq.
RUN apt-get update \
    && apt-get install --yes --no-install-recommends jq \
    && rm -rf /var/lib/apt/lists/*

# Claude Code refuses --dangerously-skip-permissions as root, so the Worker runs as its own user.
RUN useradd --create-home --shell /bin/bash worker \
    && npm install -g @anthropic-ai/claude-code@2.1.267 \
    && mkdir -p /home/worker/workspace /home/worker/tasks \
    && chown worker:worker /home/worker/workspace /home/worker/tasks

COPY --chown=worker:worker --chmod=0755 src/main/docker/poll.sh /usr/local/bin/carouselbot-worker-poll.sh

USER worker
WORKDIR /home/worker/workspace

# The manifests alone first: an edit anywhere else in the workspace then leaves npm ci cached.
COPY --chown=worker:worker src/main/docker/workspace/package.json src/main/docker/workspace/package-lock.json ./
RUN npm ci --omit=dev

COPY --chown=worker:worker src/main/docker/workspace /home/worker/workspace

ENV SERVICE_URL=http://carouselbot_service:8080
ENV POLL_INTERVAL=30
ENV ANTHROPIC_MODEL=sonnet

CMD ["/usr/local/bin/carouselbot-worker-poll.sh"]
