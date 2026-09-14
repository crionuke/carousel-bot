import {createServer} from "node:http";
import {createReadStream} from "node:fs";
import {mkdir, readFile, stat} from "node:fs/promises";
import {join, normalize, resolve} from "node:path";
import {chromium} from "playwright";

const root = resolve(process.argv[2] ?? "template");
const out = resolve(process.argv[3] ?? "out");

const NAME = /^\d{2}-[a-z0-9]+(-[a-z0-9]+)*$/;
const NAME_FORM = "NN-what: two digits from 01, then lowercase ASCII words and digits joined with hyphens";

const types = {
    ".html": "text/html; charset=utf-8",
    ".png": "image/png",
    ".webp": "image/webp",
    ".woff2": "font/woff2",
};

const serve = () => new Promise(ready => {
    const server = createServer(async (request, response) => {
        const asked = normalize(decodeURIComponent(new URL(request.url, "http://x").pathname));
        const file = join(root, asked);
        if (!file.startsWith(root)) {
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
const origin = `http://127.0.0.1:${server.address().port}`;

const browser = await chromium.launch();
const page = await browser.newPage({colorScheme: "light", deviceScaleFactor: 1});
const blockEverythingButTheTemplate = route => route.request().url().startsWith(`${origin}/`)
    ? route.continue()
    : route.abort();
await page.route("**", blockEverythingButTheTemplate);
await page.goto(`${origin}/index.html`, {waitUntil: "networkidle"});
await page.evaluate(() => document.fonts.ready);

await mkdir(out, {recursive: true});
const slides = await page.locator(".slide").all();
if (slides.length > 10) {
    throw new Error(`${slides.length} slides, but a Carousel holds at most 10`);
}
const named = await Promise.all(slides.map(async slide => ({slide, name: await slide.getAttribute("data-name")})));
const misnamed = named.find(({name}) => !NAME.test(name ?? ""));
if (misnamed) {
    throw new Error(`data-name ${misnamed.name}, but a Slide is named ${NAME_FORM}`);
}
for (const {slide, name} of named) {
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
