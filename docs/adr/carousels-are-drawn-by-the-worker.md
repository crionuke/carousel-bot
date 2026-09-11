# Carousels are drawn by the Worker

A Carousel is drawn by Claude Code running in the Worker, never by the service. The service holds the Texts, the
Tasks and the Slides, hands Tasks out and takes Carousels and Failures back; it knows nothing of how a Slide is
laid out. How the Worker draws — the skill and the renderer — lives in the Worker's image, so a change to the
drawing ships as a new Worker and touches no service code. What it draws with is the Template, and that comes
from the service with the Task: see `templates-are-files-of-the-service`.
