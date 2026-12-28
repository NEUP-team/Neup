import assert from "node:assert/strict";
import { once } from "node:events";
import { createServer } from "node:http";
import { afterEach, beforeEach, mock, test } from "node:test";
import { proxyRequest } from "../../functions/_shared/proxy.js";

const PROXY_SECRET = "test-secret";
const SITE_URL = "https://neup.test";
const CLIENT_IP = "203.0.113.7";

const nodeFetch = globalThis.fetch;

let server;
let env;
let received;
let respond;

beforeEach(async () => {
    received = [];
    respond = (response) => response.end("{}");
    server = createServer(async (request, response) => {
        const chunks = await request.toArray();
        received.push({
            method: request.method,
            url: request.url,
            headers: request.headers,
            body: Buffer.concat(chunks).toString()
        });
        respond(response);
    });
    server.listen(0, "127.0.0.1");
    await once(server, "listening");
    mock.method(globalThis, "fetch", (url, options) =>
        nodeFetch(url, { duplex: "half", ...options })
    );
    env = { SERVER_URL: `http://127.0.0.1:${server.address().port}`, PROXY_SECRET };
});

afterEach(() => {
    mock.restoreAll();
    server.closeAllConnections();
    server.close();
});

function requestOf(path, options = {}) {
    return new Request(`${SITE_URL}${path}`, { duplex: "half", ...options });
}

async function assertServerUnavailable(response) {
    assert.equal(response.status, 503);
    assert.equal(response.headers.get("Cache-Control"), "no-store");
    assert.equal((await response.json()).code, "SERVER_UNAVAILABLE");
}

test("비밀 값과 사용자 IP를 서버에 보낸다", async () => {
    await proxyRequest({
        request: requestOf("/api/v1/posts", { headers: { "CF-Connecting-IP": CLIENT_IP } }),
        env
    });

    assert.equal(received[0].headers["x-neup-proxy-secret"], PROXY_SECRET);
    assert.equal(received[0].headers["x-neup-client-ip"], CLIENT_IP);
});

test("사용자가 꾸며 보낸 비밀 값과 IP를 덮어쓴다", async () => {
    const headers = {
        "CF-Connecting-IP": CLIENT_IP,
        "X-Neup-Proxy-Secret": "fake-secret",
        "X-Neup-Client-IP": "198.51.100.1"
    };

    await proxyRequest({ request: requestOf("/api/v1/posts", { headers }), env });

    assert.equal(received[0].headers["x-neup-proxy-secret"], PROXY_SECRET);
    assert.equal(received[0].headers["x-neup-client-ip"], CLIENT_IP);
});

test("사용자 IP를 모르면 꾸며 보낸 IP를 지운다", async () => {
    const headers = { "X-Neup-Client-IP": "198.51.100.1" };

    await proxyRequest({ request: requestOf("/api/v1/posts", { headers }), env });

    assert.equal(received[0].headers["x-neup-client-ip"], "");
});

test("주소, 방식, 본문, 쿠키를 그대로 보낸다", async () => {
    const body = JSON.stringify({ reason: "목소리에 빠졌어요" });

    await proxyRequest({
        request: requestOf("/api/v1/posts?page=2&size=24", {
            method: "POST",
            headers: { Cookie: "refresh=abc" },
            body
        }),
        env
    });

    assert.equal(received[0].method, "POST");
    assert.equal(received[0].url, "/api/v1/posts?page=2&size=24");
    assert.equal(received[0].headers.cookie, "refresh=abc");
    assert.equal(received[0].body, body);
});

test("다른 서버 주소처럼 보이는 경로도 정해진 서버로만 보낸다", async () => {
    await proxyRequest({ request: requestOf("//evil.test/api/v1/posts"), env });

    assert.equal(received.length, 1);
    assert.equal(received[0].url, "//evil.test/api/v1/posts");
});

test("서버의 상태, 본문, 쿠키를 그대로 돌려준다", async () => {
    respond = (response) => {
        response.writeHead(404, { "Set-Cookie": ["a=1", "b=2"] });
        response.end('{"code":"POST_NOT_FOUND"}');
    };

    const response = await proxyRequest({ request: requestOf("/api/v1/posts/1"), env });

    assert.equal(response.status, 404);
    assert.deepEqual(response.headers.getSetCookie(), ["a=1", "b=2"]);
    assert.equal((await response.json()).code, "POST_NOT_FOUND");
});

test("리다이렉트를 따라가지 않고 돌려준다", async () => {
    const location = "https://login.test/authorize";
    respond = (response) => {
        response.writeHead(302, { Location: location });
        response.end();
    };

    const response = await proxyRequest({
        request: requestOf("/oauth2/authorization/google"),
        env
    });

    assert.equal(response.status, 302);
    assert.equal(response.headers.get("Location"), location);
    assert.equal(received.length, 1);
});

test("서버 주소나 비밀 값이 없으면 서버를 부르지 않고 503을 돌려준다", async () => {
    for (const name of ["SERVER_URL", "PROXY_SECRET"]) {
        const response = await proxyRequest({
            request: requestOf("/api/v1/posts"),
            env: { ...env, [name]: undefined }
        });
        await assertServerUnavailable(response);
    }

    assert.equal(globalThis.fetch.mock.callCount(), 0);
});

test("서버에 닿지 못하면 503을 돌려준다", async () => {
    server.close();
    await once(server, "close");

    await assertServerUnavailable(
        await proxyRequest({ request: requestOf("/api/v1/posts"), env })
    );
});

test("서버가 제한 시간 안에 답하지 않으면 503을 돌려준다", async () => {
    respond = () => {};
    const timeoutMock = mock.method(AbortSignal, "timeout", () => {
        const controller = new AbortController();
        setTimeout(() => controller.abort(), 50);
        return controller.signal;
    });

    await assertServerUnavailable(
        await proxyRequest({ request: requestOf("/api/v1/posts"), env })
    );
    assert.equal(timeoutMock.mock.calls[0].arguments[0], 35000);
});