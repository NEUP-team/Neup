const SECRET_HEADER = "X-Neup-Proxy-Secret";
const CLIENT_IP_HEADER = "X-Neup-Client-IP";
const TIMEOUT_MS = 35000;

export async function proxyRequest({ request, env, timeoutMs = TIMEOUT_MS }) {
    if (!env.SERVER_URL || !env.PROXY_SECRET) return serverUnavailable();

    try {
        return await fetch(serverUrlOf(request, env), {
            method: request.method,
            headers: proxyHeadersOf(request, env),
            body: request.body,
            redirect: "manual",
            signal: AbortSignal.timeout(timeoutMs)
        });
    } catch {
        return serverUnavailable();
    }
}

function serverUrlOf(request, env) {
    const { pathname, search } = new URL(request.url);
    const serverUrl = new URL(env.SERVER_URL);
    serverUrl.pathname = pathname;
    serverUrl.search = search;
    return serverUrl;
}

function proxyHeadersOf(request, env) {
    const headers = new Headers(request.headers);
    headers.set(SECRET_HEADER, env.PROXY_SECRET);
    headers.set(CLIENT_IP_HEADER, request.headers.get("CF-Connecting-IP") ?? "");
    return headers;
}

function serverUnavailable() {
    return Response.json(
        { code: "SERVER_UNAVAILABLE", message: "서버에 연결할 수 없습니다." },
        { status: 503, headers: { "Cache-Control": "no-store" } }
    );
}