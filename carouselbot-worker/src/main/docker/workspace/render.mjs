// Snaps every .slide of carousel.html as a 1080×1350 PNG into the directory given as the first argument.
import {createServer} from "node:http";
import {createReadStream} from "node:fs";
import {mkdir, readFile, stat} from "node:fs/promises";
import {dirname, join, normalize, resolve} from "node:path";
import {fileURLToPath} from "node:url";
import {chromium} from "playwright";

const here = dirname(fileURLToPath(import.meta.url));
const out = resolve(process.argv[2] ?? "out");

const types = {
    ".html": "text/html; charset=utf-8",
    ".png": "image/png",
    ".webp": "image/webp",
    ".woff2": "font/woff2",
};

// The page is served over HTTP rather than file://, under which Chromium refuses to load fonts.
const serve = () => new Promise(ready => {
    const server = createServer(async (request, response) => {
        const asked = normalize(decodeURIComponent(new URL(request.url, "http://x").pathname));
        const file = join(here, asked);
        if (!file.startsWith(here)) {
            response.writeHead(403).end();
            return;
        }
        try {
            await stat(file);
        } catch {
            response.writeHead(404).end();
            return;
        }
        response.writeHead(200, {"content-type": types[asked.slice(asked.lastIndexOf("."))] ?? "application/octet-stream"});
        createReadStream(file).pipe(response);
    });
    server.listen(0, "127.0.0.1", () => ready(server));
});

const server = await serve();
const address = `http://127.0.0.1:${server.address().port}/carousel.html`;

const browser = await chromium.launch();
const page = await browser.newPage({colorScheme: "light", deviceScaleFactor: 1});
await page.goto(address, {waitUntil: "networkidle"});
await page.evaluate(() => document.fonts.ready);

await mkdir(out, {recursive: true});
const slides = await page.locator(".slide").all();
if (slides.length > 10) {
    throw new Error(`${slides.length} slides, but a Carousel holds at most 10`);
}
for (const slide of slides) {
    const name = await slide.getAttribute("data-name");
    const path = join(out, `${name}.png`);
    await slide.screenshot({path});
    const png = await readFile(path);
    const width = png.readUInt32BE(16);
    const height = png.readUInt32BE(20);
    if (width !== 1080 || height !== 1350) {
        throw new Error(`${name}.png came out ${width}×${height}, but a Slide is 1080×1350`);
    }
    console.log(`${name}.png  ${width}×${height}  ${(png.length / 1024).toFixed(0)} KB`);
}

await browser.close();
server.close();
