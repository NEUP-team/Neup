import { proxyRequest } from "./proxy.js";
import { youtubeThumbnailUrlOf } from "./youtubeThumbnail.js";

const PREVIEW_BOT = new RegExp(
    [
        "Twitterbot",
        "facebookexternalhit",
        "Facebot",
        "kakaotalk-scrap",
        "line-poker",
        "Slackbot",
        "Discordbot",
        "TelegramBot",
        "WhatsApp/",
        "LinkedInBot",
        "SkypeUriPreview",
        "Bluesky Cardyb"
    ].join("|"),
    "i"
);
const POST_ID = /^[1-9]\d{0,18}$/;
const PREVIEW_TAG =
    /\s*<meta (?:name="(?:description|twitter:card)"|property="og:\w+") content="[^"]*">/g;
const TIMEOUT_MS = 5000;

export async function previewPost({ request, env, params, next }) {
    const page = await next();
    const isBot = PREVIEW_BOT.test(request.headers.get("User-Agent") ?? "");
    if (!isBot || page.status !== 200 || !POST_ID.test(params.postId)) return page;

    const post = await fetchPost(request, env, params.postId);
    if (!post) return page;

    const postUrl = new URL(`/post/${params.postId}`, request.url).href;
    const html = withPreviewTags(await page.text(), previewTagsOf(post, postUrl));
    const headers = new Headers(page.headers);
    headers.delete("ETag");
    headers.delete("Content-Length");
    return new Response(html, { headers });
}

async function fetchPost(request, env, postId) {
    const postRequest = new Request(new URL(`/api/v1/posts/${postId}`, request.url), {
        headers: { "CF-Connecting-IP": request.headers.get("CF-Connecting-IP") ?? "" }
    });

    try {
        const response = await proxyRequest({ request: postRequest, env, timeoutMs: TIMEOUT_MS });
        if (response.status !== 200) return null;

        const { subjectName, reason, guides, isHidden } = await response.json();
        if (!subjectName || !reason || isHidden) return null;
        return { subjectName, reason, guides: guides ?? [] };
    } catch {
        return null;
    }
}

function previewTagsOf({ subjectName, reason, guides }, postUrl) {
    const title = `${subjectName}에 빠진 이유`;
    const description = reason.replace(/\s+/g, " ").trim();
    const imageUrl = guides
        .filter(({ kind }) => kind === "VIDEO")
        .map(({ url }) => youtubeThumbnailUrlOf(url))
        .find((url) => url);

    const tags = [
        metaTag("name", "description", description),
        metaTag("property", "og:type", "article"),
        metaTag("property", "og:site_name", "늪"),
        metaTag("property", "og:title", title),
        metaTag("property", "og:description", description),
        metaTag("property", "og:url", postUrl),
        metaTag("name", "twitter:card", imageUrl ? "summary_large_image" : "summary")
    ];
    if (imageUrl) tags.push(metaTag("property", "og:image", imageUrl));
    return tags;
}

function withPreviewTags(html, tags) {
    return html
        .replace(PREVIEW_TAG, "")
        .replace("</head>", () => `    ${tags.join("\n    ")}\n</head>`);
}

function metaTag(attribute, name, content) {
    return `<meta ${attribute}="${name}" content="${escapeHtml(content)}">`;
}

function escapeHtml(text) {
    return text
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;");
}