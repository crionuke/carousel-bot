# Carousels are drawn by the Worker

A Carousel is drawn by Claude Code running in the Worker, never by the service. The service holds the Texts, the
Tasks and the Slides, hands Tasks out and takes Carousels and Failures back; it knows nothing of how a Slide is
laid out. What the Worker draws with — the skill, the template, the renderer — lives in the Worker's image, so a
change to the drawing ships as a new Worker and touches no service code.
