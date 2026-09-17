#!/usr/bin/env python3
"""Build a browsable copy of every Template: the samples drawn, the way a browser would never draw them itself.

A Template's index.html keeps one <template data-kind="…"> sample per kind of Slide, and a browser draws nothing
that sits inside a <template> — the Worker is what clones a sample into the body. Opening index.html therefore
shows an empty page. This writes a preview.html beside every copied index.html: the same file, its own styles,
fonts and pictures beside it, plus one insert that clones every sample into the body. ALL-TEMPLATES.html at the
top lists what was found, each Template's first sample shown in place.

The copy is written outside the repository and is meant to be served, not kept.
"""

import argparse
import html
import pathlib
import shutil
import sys
import tempfile
import typing

MARKER = ".templates-preview"
INDEX = "ALL-TEMPLATES.html"
WIDTH, HEIGHT = 1080, 1350
SHOT = 0.25
GAP = 20
COLUMNS = 4

# Cloned into the body by preview.html. ?only=first leaves the first sample alone, bare, for the thumbnails.
INSERT = """
<style>
    .pv-label {
        margin: 40px 0 8px;
        font: 600 15px/1.4 ui-monospace, SFMono-Regular, Menlo, monospace;
        letter-spacing: 0.08em;
        text-transform: uppercase;
        color: #8a8693;
    }
    .pv-bare { margin: 0; }
    .pv-bare .slide { margin: 0 !important; }
</style>
<script>
    (() => {
        const bare = new URLSearchParams(location.search).get("only") === "first";
        const samples = [...document.querySelectorAll("template[data-kind]")];
        const host = document.createElement("div");
        host.style.cssText = "width: 1080px; margin: 0 auto;";
        if (bare) {
            host.className = "pv-bare";
            document.body.classList.add("pv-bare");
        }
        for (const sample of bare ? samples.slice(0, 1) : samples) {
            if (!bare) {
                const label = document.createElement("p");
                label.className = "pv-label";
                label.textContent = sample.dataset.kind;
                host.appendChild(label);
            }
            host.appendChild(sample.content.cloneNode(true));
        }
        document.body.appendChild(host);
    })();
</script>
</body>"""

PAGE = """<!DOCTYPE html>
<html lang="ru">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Шаблоны carouselbot</title>
<style>
  :root {{
    --page: #f6f5f2;
    --card: #ffffff;
    --ink: #17161a;
    --soft: #55525c;
    --hint: #8a8693;
    --line: #e3e0da;
    --accent: #6b4df6;
  }}
  @media (prefers-color-scheme: dark) {{
    :root:not([data-theme="light"]) {{
      --page: #121116;
      --card: #1b1a21;
      --ink: #f1f0f4;
      --soft: #b7b3c1;
      --hint: #827e8d;
      --line: #2a2932;
      --accent: #a892ff;
    }}
  }}
  * {{ box-sizing: border-box; }}
  body {{
    margin: 0;
    padding: 48px 16px 80px;
    background: var(--page);
    color: var(--ink);
    font: 16px/1.55 -apple-system, "Segoe UI", system-ui, sans-serif;
  }}
  main {{ max-width: {page_width}px; margin: 0 auto; }}
  h1 {{ margin: 0 0 8px; font-size: 30px; letter-spacing: -0.02em; }}
  p {{ margin: 0 0 8px; max-width: 70ch; color: var(--soft); }}
  h2 {{
    margin: 44px 0 18px;
    font-size: 13px;
    letter-spacing: 0.1em;
    text-transform: uppercase;
    color: var(--hint);
  }}
  /* Cards of a fixed width: the sample is drawn at {width}x{height} and scaled by exactly {shot}. */
  .group {{ display: grid; grid-template-columns: repeat(auto-fill, {shot_width}px); gap: {gap}px; }}
  .card {{
    display: flex;
    flex-direction: column;
    overflow: hidden;
    background: var(--card);
    border: 1px solid var(--line);
    border-radius: 14px;
  }}
  .shot {{
    display: block;
    overflow: hidden;
    width: {shot_width}px;
    height: {shot_height}px;
    border-bottom: 1px solid var(--line);
    background: var(--page);
  }}
  .shot iframe {{
    display: block;
    width: {width}px;
    height: {height}px;
    border: 0;
    transform: scale({shot});
    transform-origin: top left;
    pointer-events: none;
  }}
  .meta {{ display: flex; flex-direction: column; gap: 3px; padding: 12px 14px 14px; }}
  .title {{ font-size: 17px; font-weight: 600; }}
  .title a {{ color: var(--ink); text-decoration: none; }}
  .title a:hover {{ color: var(--accent); text-decoration: underline; }}
  .key {{ color: var(--hint); font-family: ui-monospace, SFMono-Regular, Menlo, monospace; font-size: 12px; }}
  .links {{ font-size: 14px; }}
  .links a {{ color: var(--accent); text-decoration: none; }}
  .links a:hover {{ text-decoration: underline; }}
  .links span {{ color: var(--line); }}
  footer {{ margin-top: 52px; max-width: 80ch; color: var(--hint); font-size: 14px; }}
</style>
</head>
<body>
<main>
  <h1>Шаблоны carouselbot</h1>
  <p>Первый слайд каждого шаблона показан прямо здесь. <b>Все слайды</b> открывают <code>preview.html</code> —
    образец каждого вида слайда в натуральную величину, {width}×{height}.</p>
  <p>Сам <code>index.html</code> в браузере пуст не по ошибке: образцы лежат внутри
    <code>&lt;template data-kind&gt;</code>, а такое содержимое браузер не рисует — его достаёт Воркер, когда
    заполняет копию. <code>preview.html</code> — тот же файл с одной вставкой, которая клонирует образцы в тело
    страницы.</p>
{groups}
  <footer>Копия из <code>{root}</code>. Файлы <code>preview.html</code> живут только в ней — в репозиторий они не
    попадают. Перед мержем шаблон всё равно проходит через <code>render.mjs</code> Воркера: этот просмотр — для
    глаза, не замена stress-render.</footer>
</main>
</body>
</html>
"""

CARD = """    <article class="card">
      <a class="shot" href="{path}/preview.html"><iframe src="{path}/preview.html?only=first" title="{title}"
        loading="lazy" scrolling="no"></iframe></a>
      <div class="meta">
        <span class="title"><a href="{path}/preview.html">{order}{title}</a></span>
        <span class="key">{path}</span>
        <span class="links"><a href="{path}/preview.html">все слайды</a> <span>·</span>
          <a href="{path}/TEMPLATE.md">правила</a> <span>·</span> <a href="{path}/index.html">index.html</a></span>
      </div>
    </article>
"""


class Template(typing.NamedTuple):
    """A Template as this script needs it: where it is, and what its TEMPLATE.md calls it."""

    path: pathlib.Path
    title: str
    order: float

    @classmethod
    def read(cls, path: pathlib.Path) -> "Template":
        """Title and order off the front matter; a Template that names neither is called by its key and goes last."""
        title, order = path.name, float("inf")
        try:
            lines = (path / "TEMPLATE.md").read_text(encoding="utf-8").splitlines()
        except OSError:
            lines = []
        if lines[:1] == ["---"]:
            for line in lines[1:]:
                if line.strip() == "---":
                    break
                key, _, value = (word.strip() for word in line.partition(":"))
                if key == "title" and value:
                    title = value
                elif key == "order":
                    try:
                        order = float(value)
                    except ValueError:
                        pass
        return cls(path, title, order)


def groups(root: pathlib.Path) -> list[tuple[str, list[Template]]]:
    """Every Template of the root, in the groups the layout of the repository puts them in.

    A Template is a directory, so a new key needs no change here. `common/` is offered to every Author, each
    `authors/<telegram id>/` to that Author alone.
    """
    found = []
    for group in [root / "common", *sorted(p for p in (root / "authors").glob("*") if p.is_dir())]:
        templates = []
        for path in sorted(p for p in group.glob("*") if p.is_dir()):
            if (path / "index.html").is_file():
                templates.append(Template.read(path))
            else:
                print(f"skipped, no index.html: {path}", file=sys.stderr)
        if templates:
            found.append((group.name, sorted(templates, key=lambda t: (t.order, t.path.name))))
    return found


def take(out: pathlib.Path) -> None:
    """The directory the copy goes into, emptied where it is this script's to empty."""
    if not out.exists():
        out.mkdir(parents=True)
    elif not out.is_dir():
        sys.exit(f"{out} is no directory")
    elif (out / MARKER).exists():
        shutil.rmtree(out)
        out.mkdir()
    elif any(out.iterdir()):
        sys.exit(f"{out} holds something else — name an empty directory or one this script wrote")
    (out / MARKER).touch()


def preview(index: pathlib.Path) -> bool:
    """preview.html beside a copied index.html: the same file, the samples cloned into the body."""
    page = index.read_text(encoding="utf-8")
    if "</body>" not in page:
        print(f"skipped, no </body>: {index}", file=sys.stderr)
        return False
    (index.parent / "preview.html").write_text(page.replace("</body>", INSERT.lstrip("\n"), 1), encoding="utf-8")
    return True


def build(root: pathlib.Path, out: pathlib.Path) -> int:
    found = groups(root)
    if not found:
        sys.exit(f"no Template under {root}")
    take(out)
    drawn = 0
    body = []
    for group, templates in found:
        cards = []
        for template in templates:
            path = template.path.relative_to(root)
            shutil.copytree(template.path, out / path)
            if not preview(out / path / "index.html"):
                shutil.rmtree(out / path)
                continue
            cards.append(CARD.format(
                path=html.escape(str(path)),
                title=html.escape(template.title),
                order="" if template.order == float("inf") else f"{template.order:g}. ",
            ))
            drawn += 1
        if not cards:
            continue
        head = "Общие — доступны каждому Автору" if group == "common" else f"Авторские — только для Автора {group}"
        body.append(f'  <h2>{html.escape(head)}</h2>\n  <div class="group">\n{"".join(cards)}  </div>\n')
    (out / INDEX).write_text(PAGE.format(
        groups="".join(body),
        root=html.escape(str(root)),
        width=WIDTH,
        height=HEIGHT,
        shot=SHOT,
        shot_width=round(WIDTH * SHOT),
        shot_height=round(HEIGHT * SHOT, 1),
        gap=GAP,
        page_width=COLUMNS * round(WIDTH * SHOT) + (COLUMNS - 1) * GAP + 2 * GAP,
    ), encoding="utf-8")
    print(f"templates: {drawn}")
    print(f"dir       {out}")
    print(f"index     {out / INDEX}")
    return 0


def main() -> int:
    repo = pathlib.Path(__file__).resolve().parents[4]
    parser = argparse.ArgumentParser(description="Build a browsable copy of every Template.")
    parser.add_argument(
        "--root",
        type=pathlib.Path,
        default=repo / "carouselbot-service/src/main/resources/templates",
        help="the templates directory to read (default: the service's own)",
    )
    parser.add_argument(
        "--out",
        type=pathlib.Path,
        help="where to write the copy (default: a fresh temporary directory)",
    )
    args = parser.parse_args()
    root = args.root.resolve()
    if not root.is_dir():
        sys.exit(f"{root} is no directory")
    out = args.out.resolve() if args.out else pathlib.Path(tempfile.mkdtemp(prefix="templates-preview-"))
    return build(root, out)


if __name__ == "__main__":
    raise SystemExit(main())
