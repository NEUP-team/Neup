const MAX_EVENTS_PER_OPEN = 5;
const MAX_MESSAGE_LENGTH = 200;
const STACK_FRAMES_IN_KEY = 10;
const LEAVE_WAIT_MS = 1000;
const LEAVE_CANCEL_MS = 3000;
const RESPONSE_ERROR_TYPE = /Serialization|Json|MissingField|ResponseException/;
const RESPONSE_ERROR_LOCATION = /at path:? \$\S*/;
const URL_QUERY = /[?#]\S*/g;
const APP_SCRIPT_PATH = /^\/[\w.-]+\.(m?js|wasm)(:|$)/;
const KOTLIN_CAUSE = /^Caused by: (?:[\w$]+\.)*([\w$]+)(?:: (.*))?$/gm;

export function trackLeaving(window) {
    let isLeaving = false;
    window.addEventListener("beforeunload", () => {
        isLeaving = true;
        window.setTimeout(() => { isLeaving = false; }, LEAVE_CANCEL_MS);
    });
    window.addEventListener("pagehide", () => { isLeaving = true; });
    window.addEventListener("pageshow", () => { isLeaving = false; });

    return () => isLeaving;
}

export function createEventFilter({ origin, userAgent, isLeaving, wait = waitFor }) {
    const sentEventKeys = new Set();

    return async function filterEvent(event, hint) {
        if (isLeaving()) return null;

        const exceptions = event.exception?.values ?? [];
        const cause = rootCauseOf(hint?.originalException);
        if (cause) exceptions.unshift(cause);
        for (const exception of exceptions) {
            exception.value = safeMessage(exception);
            if (exception.stacktrace) {
                exception.stacktrace.frames = exception.stacktrace.frames.filter(
                    (frame) => isAppFrame(frame, origin)
                );
            }
        }
        if (event.message) event.message = safeText(event.message);
        delete event.extra;

        event.request = {
            url: removeQuery(event.request?.url ?? ""),
            headers: { "User-Agent": userAgent }
        };

        await wait(LEAVE_WAIT_MS);
        if (isLeaving()) return null;

        const key = eventKey(event.message, exceptions);
        if (sentEventKeys.has(key) || sentEventKeys.size >= MAX_EVENTS_PER_OPEN) return null;

        sentEventKeys.add(key);
        return event;
    };
}

export function removeQuery(text) {
    return text.replace(URL_QUERY, "");
}

function waitFor(ms) {
    return new Promise((resolve) => setTimeout(resolve, ms));
}

function rootCauseOf(error) {
    const stack = typeof error?.stack === "string" ? error.stack : "";
    const cause = [...stack.matchAll(KOTLIN_CAUSE)].at(-1);
    return cause ? { type: cause[1], value: cause[2] ?? "" } : null;
}

function safeMessage({ type = "", value = "" }) {
    if (RESPONSE_ERROR_TYPE.test(type)) return value.match(RESPONSE_ERROR_LOCATION)?.[0] ?? "";
    return safeText(value);
}

function isAppFrame({ filename = "" }, origin) {
    if (!filename.startsWith(origin)) return false;
    return APP_SCRIPT_PATH.test(filename.slice(origin.length));
}

function safeText(text) {
    return removeQuery(text.split("\n")[0]).slice(0, MAX_MESSAGE_LENGTH);
}

function eventKey(message, exceptions) {
    const exceptionKeys = exceptions.map(({ type, value, stacktrace }) => {
        const topFrames = (stacktrace?.frames ?? []).slice(-STACK_FRAMES_IN_KEY);
        return [type, value, ...topFrames.map((frame) => frame.function)];
    });
    return JSON.stringify([message, exceptionKeys]);
}