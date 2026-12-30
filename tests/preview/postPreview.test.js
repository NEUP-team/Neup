import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";
import { afterEach, beforeEach, mock, test } from "node:test";
import { previewPost } from "../../functions/_shared/postPreview.js";

const SITE_URL = "https://neup.test";
const CLIENT_IP = "203.0.113.7";
const BOT = "Twitterbot/1.0";
const DEFAULT_DESCRIPTION = "나의 최애를 소개하고 다음에 빠질 것을 찾는 곳";
const THUMBNAIL_URL = "https://i.ytimg.com/vi/xa0nTVffjYs/hqdefault.jpg";
const PAGE_URL = new URL(
    "../../composeApp/src/wasmJsMain/resources/index.html",
    import.meta.url
);

const pageHtml = await readFile(PAGE_URL, "utf8");
const env = { SERVER_URL: "https://server.test", PROXY_SECRET: "test-secret" };

let post;
let respond;

beforeEach(() => {
    post = {
        id: 1,
        author: { id: 3, nickname: "모카" },
        subjectName: "뜨개질",
        reason: "실 한 타래가 목도리가 돼요.",
        guides: [],
        isHidden: false
    };
    respond = () => Response.json(post);
    mock.method(globalThis, "fetch", async (url, options) => respond(url, options));
});

afterEach(() => mock.restoreAll());

function open({ userAgent = BOT, path = "/post/1", postId = "1", headers = {}, ...context } = {}) {
    return previewPost({
        request: new Request(`${SITE_URL}${path}`, {
            headers: { "User-Agent": userAgent, "CF-Connecting-IP": CLIENT_IP, ...headers }
        }),
        env,
        params: { postId },
        next: async () => new Response(pageHtml, {
            headers: { ETag: '"page"', "X-Frame-Options": "DENY" }
        }),
        ...context
    });
}

function contentsOf(html, name) {
    const tag = new RegExp(`<meta (?:name|property)="${name}" content="([^"]*)">`, "g");
    return [...html.matchAll(tag)].map(([, content]) => content);
}

async function assertDefaultPreview(response) {
    assert.equal(response.status, 200);
    assert.equal(await response.text(), pageHtml);
}

test("화면 파일에 늪 기본 소개가 있다", () => {
    assert.deepEqual(contentsOf(pageHtml, "og:title"), ["늪"]);
    assert.deepEqual(contentsOf(pageHtml, "og:description"), [DEFAULT_DESCRIPTION]);
    assert.deepEqual(contentsOf(pageHtml, "description"), [DEFAULT_DESCRIPTION]);
    assert.deepEqual(contentsOf(pageHtml, "twitter:card"), ["summary"]);
});

test("로봇에게 최애 이름과 빠진 이유를 한 번씩만 넣어 준다", async () => {
    const html = await (await open()).text();

    assert.deepEqual(contentsOf(html, "og:title"), ["뜨개질에 빠진 이유"]);
    assert.deepEqual(contentsOf(html, "og:description"), [post.reason]);
    assert.deepEqual(contentsOf(html, "description"), [post.reason]);
    assert.deepEqual(contentsOf(html, "og:type"), ["article"]);
    assert.deepEqual(contentsOf(html, "og:site_name"), ["늪"]);
    assert.deepEqual(contentsOf(html, "twitter:card"), ["summary"]);
    assert.deepEqual(contentsOf(html, "og:image"), []);
    assert.ok(html.includes('src="composeApp.js"'));
    assert.ok(!html.includes("모카"));
});

test("어느 메뉴에서 연 글이든 공유 주소를 대표 주소로 알린다", async () => {
    for (const path of ["/post/1", "/search/post/1", "/my-page/post/1?a=1"]) {
        const html = await (await open({ path })).text();
        assert.deepEqual(contentsOf(html, "og:url"), [`${SITE_URL}/post/1`]);
    }
});

test("보안 헤더는 남기고 화면 파일의 ETag는 뺀다", async () => {
    const response = await open();

    assert.equal(response.headers.get("X-Frame-Options"), "DENY");
    assert.equal(response.headers.get("ETag"), null);
});

test("글에 넣은 태그와 따옴표는 글자로만 나온다", async () => {
    post.subjectName = '"><script>alert(1)</script>';
    post.reason = "$& $' A&B <b>'굵게'</b>";

    const html = await (await open()).text();

    assert.ok(!html.includes("<script>alert"));
    assert.deepEqual(contentsOf(html, "og:title"), [
        "&quot;&gt;&lt;script&gt;alert(1)&lt;/script&gt;에 빠진 이유"
    ]);
    assert.deepEqual(contentsOf(html, "og:description"), [
        "$&amp; $' A&amp;B &lt;b&gt;'굵게'&lt;/b&gt;"
    ]);
});

test("빠진 이유의 줄바꿈은 띄어쓰기로 바꾼다", async () => {
    post.reason = "첫 줄\n\n둘째 줄\r\n셋째 줄";

    const html = await (await open()).text();

    assert.deepEqual(contentsOf(html, "og:description"), ["첫 줄 둘째 줄 셋째 줄"]);
});

test("첫 번째 유튜브 영상의 그림을 크게 보여 준다", async () => {
    post.guides = [
        { kind: "PHOTO", url: "https://photo.test/a.jpg" },
        { kind: "LINK", url: "https://youtu.be/aaaaaaaaaaa" },
        { kind: "VIDEO", url: "https://video.test/watch?v=bbbbbbbbbbb" },
        { kind: "VIDEO", url: "https://www.youtube.com/watch?v=xa0nTVffjYs&t=90" },
        { kind: "VIDEO", url: "https://youtu.be/ccccccccccc" }
    ];

    const html = await (await open()).text();

    assert.deepEqual(contentsOf(html, "og:image"), [THUMBNAIL_URL]);
    assert.deepEqual(contentsOf(html, "twitter:card"), ["summary_large_image"]);
});

test("유튜브 주소의 여러 모양에서 그림을 찾는다", async () => {
    const urls = [
        "https://youtu.be/xa0nTVffjYs?t=90",
        "http://m.youtube.com/watch?list=a&v=xa0nTVffjYs#t",
        "https://WWW.YouTube.com/shorts/xa0nTVffjYs",
        "https://youtube.com/embed/xa0nTVffjYs/",
        "https://youtube.com/live/xa0nTVffjYs",
        "https://www.youtube-nocookie.com/v/xa0nTVffjYs"
    ];

    for (const url of urls) {
        post.guides = [{ kind: "VIDEO", url }];
        const html = await (await open()).text();
        assert.deepEqual(contentsOf(html, "og:image"), [THUMBNAIL_URL], url);
    }
});

test("유튜브 영상 주소가 아니면 그림을 넣지 않는다", async () => {
    const urls = [
        "https://youtube.com.evil.test/watch?v=xa0nTVffjYs",
        "https://evil.test/youtu.be/xa0nTVffjYs",
        "https://www.youtube.com/watch?v=short",
        "https://www.youtube.com/watch",
        "https://www.youtube.com/@channel",
        "https://youtu.be/",
        "주소 아님"
    ];

    for (const url of urls) {
        post.guides = [{ kind: "VIDEO", url }];
        const html = await (await open()).text();
        assert.deepEqual(contentsOf(html, "og:image"), [], url);
        assert.deepEqual(contentsOf(html, "og:title"), ["뜨개질에 빠진 이유"], url);
    }
});

test("서버에 로그인 정보는 빼고 사용자 IP와 비밀 값만 보낸다", async () => {
    await open({ headers: { Cookie: "refresh_token=abc", Authorization: "Bearer abc" } });

    const [url, options] = globalThis.fetch.mock.calls[0].arguments;
    assert.equal(url.href, "https://server.test/api/v1/posts/1");
    assert.equal(options.method, "GET");
    assert.equal(options.headers.get("X-Neup-Client-IP"), CLIENT_IP);
    assert.equal(options.headers.get("X-Neup-Proxy-Secret"), env.PROXY_SECRET);
    assert.equal(options.headers.get("Cookie"), null);
    assert.equal(options.headers.get("Authorization"), null);
});

test("미리보기 로봇을 알아본다", async () => {
    const userAgents = [
        "facebookexternalhit/1.1 (+http://www.facebook.com/externalhit_uatext.php)",
        "facebookexternalhit/1.1; kakaotalk-scrap/1.0; +https://devtalk.kakao.com/t/scrap/33984",
        "Slackbot-LinkExpanding 1.0 (+https://api.slack.com/robots)",
        "Mozilla/5.0 (compatible; Discordbot/2.0; +https://discordapp.com)",
        "TelegramBot (like TwitterBot)",
        "WhatsApp/2.23.20.0"
    ];

    for (const userAgent of userAgents) {
        const html = await (await open({ userAgent })).text();
        assert.deepEqual(contentsOf(html, "og:title"), ["뜨개질에 빠진 이유"], userAgent);
    }
});

test("사람에게는 서버를 부르지 않고 화면 파일을 그대로 준다", async () => {
    const userAgents = [
        "",
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/140.0.0.0 Safari/537.36",
        "Mozilla/5.0 (iPhone; CPU iPhone OS 18_2 like Mac OS X) Mobile/15E148 KAKAOTALK 25.1.0",
        "Mozilla/5.0 (iPhone; CPU iPhone OS 18_2 like Mac OS X) Mobile/15E148 Twitter for iPhone",
        "Mozilla/5.0 (Linux; Android 15) Mobile Safari/537.36 [FB_IAB/FB4A;FBAV/500.0.0;]",
        "Mozilla/5.0 (Linux; Android 15) Mobile Safari/537.36 Line/15.0.0/IAB"
    ];

    for (const userAgent of userAgents) {
        const response = await open({ userAgent });
        assert.equal(response.headers.get("ETag"), '"page"');
        await assertDefaultPreview(response);
    }
    assert.equal(globalThis.fetch.mock.callCount(), 0);
});

test("글 번호가 아니면 서버를 부르지 않는다", async () => {
    const postIds = ["", "abc", "0", "-1", "1.5", "1/comments", "../users/1", "1".repeat(20)];

    for (const postId of postIds) {
        await assertDefaultPreview(await open({ postId }));
    }
    assert.equal(globalThis.fetch.mock.callCount(), 0);
});

test("볼 수 없는 글과 서버 오류에는 늪 기본 소개를 준다", async () => {
    for (const status of [302, 400, 403, 404, 429, 500, 503]) {
        respond = () => Response.json({ code: "ERROR", message: "내부 정보" }, { status });
        await assertDefaultPreview(await open());
    }
});

test("숨겨진 글이 와도 내용을 넣지 않는다", async () => {
    post.isHidden = true;

    await assertDefaultPreview(await open());
});

test("서버 응답이 깨졌거나 값이 없으면 늪 기본 소개를 준다", async () => {
    const bodies = ["<html>", "null", "{}", '{"subjectName":"뜨개질"}', '{"reason":"이유"}'];

    for (const body of bodies) {
        respond = () => new Response(body);
        await assertDefaultPreview(await open());
    }
});

test("입문 자료가 응답에 없어도 제목과 설명을 준다", async () => {
    delete post.guides;

    const html = await (await open()).text();

    assert.deepEqual(contentsOf(html, "og:title"), ["뜨개질에 빠진 이유"]);
});

test("서버에 닿지 못하거나 설정이 없으면 늪 기본 소개를 준다", async () => {
    respond = () => {
        throw new TypeError("fetch failed");
    };

    await assertDefaultPreview(await open());
    await assertDefaultPreview(await open({ env: {} }));
});

test("서버가 5초 안에 답하지 않으면 늪 기본 소개를 준다", async () => {
    const timeoutMock = mock.method(AbortSignal, "timeout", () => AbortSignal.abort());
    respond = (url, { signal }) => {
        signal.throwIfAborted();
        return Response.json(post);
    };

    await assertDefaultPreview(await open());
    assert.equal(timeoutMock.mock.calls[0].arguments[0], 5000);
});

test("화면 파일을 새로 주지 않는 응답은 그대로 돌려준다", async () => {
    const page = new Response(null, { status: 304 });

    assert.equal(await open({ next: async () => page }), page);
    assert.equal(globalThis.fetch.mock.callCount(), 0);
});