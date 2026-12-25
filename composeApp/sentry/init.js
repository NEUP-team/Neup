import {
    breadcrumbsIntegration,
    browserApiErrorsIntegration,
    dedupeIntegration,
    eventFiltersIntegration,
    functionToStringIntegration,
    globalHandlersIntegration,
    httpContextIntegration,
    init,
    linkedErrorsIntegration
} from "@sentry/browser";

const MAX_EVENTS_PER_OPEN = 5;
const MAX_MESSAGE_LENGTH = 200;
const STACK_FRAMES_IN_KEY = 10;
const BROWSER_ID_KEY = "neup.browserId";
const RESPONSE_ERROR_TYPE = /Serialization|Json|MissingField|ResponseException/;
const RESPONSE_ERROR_LOCATION = /at path:? \$\S*/;
const URL_QUERY = /[?#]\S*/g;
const APP_SCRIPT_PATH = /^\/[\w.-]+\.(m?js|wasm)(:|$)/;

const sentEventKeys = new Set();

if (SENTRY_DSN) {
    init({
        dsn: SENTRY_DSN,
        environment: SENTRY_ENVIRONMENT,
        release: SENTRY_RELEASE,
        defaultIntegrations: false,
        integrations: [
            eventFiltersIntegration(),
            functionToStringIntegration(),
            browserApiErrorsIntegration(),
            globalHandlersIntegration(),
            linkedErrorsIntegration(),
            dedupeIntegration(),
            httpContextIntegration(),
            breadcrumbsIntegration({ console: false, dom: false, sentry: false, xhr: false })
        ],
        dataCollection: {
            userInfo: false,
            cookies: false,
            httpHeaders: false,
            httpBodies: [],
            urlQueryParams: false
        },
        sendClientReports: false,
        initialScope: { user: { id: browserId() } },
        beforeBreadcrumb: removeQueryFromBreadcrumb,
        beforeSend: filterEvent
    });
}

function browserId() {
    try {
        const savedId = localStorage.getItem(BROWSER_ID_KEY);
        if (savedId) return savedId;

        const newId = crypto.randomUUID();
        localStorage.setItem(BROWSER_ID_KEY, newId);
        return newId;
    } catch {
        return undefined;
    }
}

function removeQueryFromBreadcrumb(breadcrumb) {
    const data = breadcrumb.data ?? {};
    for (const key of ["url", "from", "to"]) {
        if (data[key]) data[key] = removeQuery(data[key]);
    }
    return breadcrumb;
}

function filterEvent(event) {
    const exceptions = event.exception?.values ?? [];
    for (const exception of exceptions) {
        exception.value = safeMessage(exception);
        if (exception.stacktrace) {
            exception.stacktrace.frames = exception.stacktrace.frames.filter(isAppFrame);
        }
    }
    if (event.message) event.message = safeText(event.message);
    delete event.extra;

    event.request = {
        url: removeQuery(event.request?.url ?? ""),
        headers: { "User-Agent": navigator.userAgent }
    };

    const key = eventKey(event.message, exceptions);
    if (sentEventKeys.has(key) || sentEventKeys.size >= MAX_EVENTS_PER_OPEN) return null;

    sentEventKeys.add(key);
    return event;
}

function safeMessage({ type = "", value = "" }) {
    if (RESPONSE_ERROR_TYPE.test(type)) return value.match(RESPONSE_ERROR_LOCATION)?.[0] ?? "";
    return safeText(value);
}

function isAppFrame({ filename = "" }) {
    if (!filename.startsWith(location.origin)) return false;
    return APP_SCRIPT_PATH.test(filename.slice(location.origin.length));
}

function safeText(text) {
    return removeQuery(text.split("\n")[0]).slice(0, MAX_MESSAGE_LENGTH);
}

function removeQuery(text) {
    return text.replace(URL_QUERY, "");
}

function eventKey(message, exceptions) {
    const exceptionKeys = exceptions.map(({ type, value, stacktrace }) => {
        const topFrames = (stacktrace?.frames ?? []).slice(-STACK_FRAMES_IN_KEY);
        return [type, value, ...topFrames.map((frame) => frame.function)];
    });
    return JSON.stringify([message, exceptionKeys]);
}